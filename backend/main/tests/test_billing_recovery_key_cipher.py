from __future__ import annotations

import pytest

from app.error.billing_purchase_error import BillingPurchaseError
from app.service.billing.billing_recovery_key_cipher import BillingRecoveryKeyCipher

ENCRYPTION_KEY = "AAECAwQFBgcICQoLDA0ODxAREhMUFRYXGBkaGxwdHh8="
CIPHERTEXT = (
    b"gAAAAABq-9sIP72WwgSP9aEmWC-6iX6QCdFq6u5i9OJNdup-Gbb46vg6dhjKIsCXi7js7qOhvpwFGottZu1aMhop_"
    b"SxTdpghqCDgsn_h5OjLhJkVL7B_sCCsIeDW0Z155IElfA1CWMP-6FF5lHw9gghxIUgB45Ehpw=="
)


def test_product_rename_preserves_existing_recovery_key_ciphertext() -> None:
    cipher = BillingRecoveryKeyCipher(
        ENCRYPTION_KEY,
    )
    assert (
        cipher.open(
            "fixture-owner",
            CIPHERTEXT,
        )
        == "fixture-recovery-key"
    )
    with pytest.raises(
        BillingPurchaseError,
    ):
        cipher.open(
            "another-owner",
            CIPHERTEXT,
        )
