from __future__ import annotations

import asyncio
import os
from datetime import UTC, datetime, timedelta
from pathlib import Path
from types import SimpleNamespace

import pytest
from appstoreserverlibrary.models.Environment import Environment
from appstoreserverlibrary.models.Status import Status
from sqlalchemy import select, update

from app.core.configuration.configuration import Configuration
from app.database.billing_subscription_db import BillingSubscriptionDB
from app.error.billing_purchase_error import BillingPurchaseError
from tests.support.billing.billing_test_context import BillingTestContext


def test_apple_environments_keep_separate_transactions_and_reconciliation(
    tmp_path: Path,
    configuration: Configuration,
) -> None:
    async def run() -> None:
        async with BillingTestContext(
            tmp_path,
            configuration,
        ) as ctx:
            owners = {
                environment: str(
                    (await ctx.service.register()).ownerId,
                )
                for environment in (Environment.PRODUCTION, Environment.SANDBOX)
            }
            transactions = {
                environment: SimpleNamespace(
                    transactionId="latest-renewal",
                    appAccountToken=owner,
                    originalTransactionId="shared-original-id",
                    productId="test.monthly",
                    expiresDate=int(
                        (
                            datetime.now(
                                UTC,
                            )
                            + timedelta(
                                days=30,
                            )
                        ).timestamp()
                        * 1000,
                    ),
                    revocationDate=None,
                )
                for environment, owner in owners.items()
            }
            renewal = SimpleNamespace(
                gracePeriodExpiresDate=None,
                autoRenewStatus=1,
            )
            ctx.apple.current.side_effect = lambda original_id, environment: (
                transactions[environment],
                renewal,
                Status.ACTIVE,
            )
            for environment, owner in owners.items():
                ctx.apple.transaction.return_value = (transactions[environment], environment)
                await ctx.service.sync_apple(
                    owner,
                    "signed-proof",
                )
                await ctx.service.sync_apple(
                    owner,
                    "signed-proof",
                )
                status = await ctx.service.status(
                    owner,
                )
                assert status is not None and status.source == "apple"
            async with ctx.database.session() as session, session.begin():
                subscriptions = list(
                    await session.scalars(
                        select(
                            BillingSubscriptionDB,
                        ),
                    ),
                )
                assert (
                    len(
                        subscriptions,
                    )
                    == 2
                )
                assert {row.apple_environment: row.owner_id for row in subscriptions} == {
                    environment.value: owner for environment, owner in owners.items()
                }
                await session.execute(
                    update(
                        BillingSubscriptionDB,
                    ).values(
                        updated_at=datetime.now(
                            UTC,
                        )
                        - timedelta(
                            days=1,
                        ),
                    ),
                )
            ctx.apple.current.reset_mock()
            await ctx.service.reconcile_apple()
            assert {call.args for call in ctx.apple.current.call_args_list} == {
                ("shared-original-id", Environment.PRODUCTION),
                ("shared-original-id", Environment.SANDBOX),
            }
            ctx.variables.environment = "production"
            assert (
                await ctx.service.status(
                    owners[Environment.SANDBOX],
                )
                is None
            )
            assert (
                await ctx.service.status(
                    owners[Environment.PRODUCTION],
                )
                is not None
            )
            ctx.apple.transaction.return_value = (transactions[Environment.SANDBOX], Environment.SANDBOX)
            with pytest.raises(
                BillingPurchaseError,
            ):
                await ctx.service.sync_apple(
                    owners[Environment.SANDBOX],
                    "signed-proof",
                )

    asyncio.run(
        run(),
    )


@pytest.mark.skipif(
    not os.environ.get(
        "DOGLYAD_TEST_POSTGRES_URL",
    ),
    reason="requires PostgreSQL row locks",
)
def test_concurrent_apple_updates_read_current_state_in_commit_order(
    tmp_path: Path,
    configuration: Configuration,
) -> None:
    async def run() -> None:
        async with BillingTestContext(
            tmp_path,
            configuration,
        ) as ctx:
            owner = str(
                (await ctx.service.register()).ownerId,
            )
            latest = SimpleNamespace(
                transactionId="renewal",
                originalTransactionId="subscription",
                appAccountToken=owner,
                productId="test.monthly",
                expiresDate=int(
                    (
                        datetime.now(
                            UTC,
                        )
                        + timedelta(
                            days=1,
                        )
                    ).timestamp()
                    * 1000,
                ),
                revocationDate=None,
            )
            renewal = SimpleNamespace(
                gracePeriodExpiresDate=None,
                autoRenewStatus=1,
            )
            ctx.apple.transaction.return_value = (latest, Environment.PRODUCTION)
            first_read = asyncio.Event()
            allow_response = asyncio.Event()
            second_lock = asyncio.Event()
            lock_owner = ctx.database.lock_owner

            async def observed_lock(
                session,
                owner_id,
            ):
                if first_read.is_set():
                    second_lock.set()
                return await lock_owner(
                    session,
                    owner_id,
                )

            async def current(
                original_id,
                environment,
            ):
                if not first_read.is_set():
                    first_read.set()
                    await allow_response.wait()
                    return latest, renewal, Status.ACTIVE
                return latest, renewal, Status.REVOKED

            ctx.database.lock_owner = observed_lock
            ctx.apple.current.side_effect = current
            async with (
                asyncio.timeout(
                    5,
                ),
                asyncio.TaskGroup() as group,
            ):
                group.create_task(
                    ctx.service.sync_apple(
                        owner,
                        "signed",
                    ),
                )
                await first_read.wait()
                group.create_task(
                    ctx.service.sync_apple(
                        owner,
                        "signed",
                    ),
                )
                await second_lock.wait()
                assert ctx.apple.current.await_count == 1
                allow_response.set()
            assert ctx.apple.current.await_count == 2
            assert (
                await ctx.service.status(
                    owner,
                )
                is None
            )

    asyncio.run(
        run(),
    )
