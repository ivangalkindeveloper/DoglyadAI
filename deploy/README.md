# Virtual machine deployment

For a physical ARM64 NVIDIA DGX Spark, use [the DGX Spark guide](dgx-spark/README.md).
Do not run the amd64 VM bootstrap on DGX OS. The Spark deployment uses one Compose
directory, one inference API, and the private vLLM engines listed in its host
profile, sharing one GPU.

`deploy/` prepares a clean Ubuntu `amd64` VM for one of two services:

- `main` — the non-GPU main backend;
- `inference` — the inference backend, local vLLM, and an NVIDIA GPU.

Bootstrap installs system dependencies but deliberately does not start the service. Machine-specific configuration and secrets are transferred separately and never placed in cloud-init or provider metadata.

## Image checks and non-root runtime

The image workflow runs Ruff lint/format checks, mypy and pytest independently for both services. The main check also runs deployment-tool tests and shell syntax checks. Main backups use an encrypted local pgBackRest repository with full copies and WAL uploaded to private Yandex Disk environment folders. A separate database image includes PostgreSQL 17 and pgBackRest and passes a full-backup/point-in-time recovery test before publication. These run for backend/deployment pull requests and pushes to `master`, and for manual image builds. Publishing remains manual; neither image can be published unless both services pass.

Before publishing each image, `deploy/verify_backend_image.py` starts it without network access using synthetic Firebase credentials and temporary storage. It checks UID/GID `10001:10001`, credential reads, rejection of credential writes, log writes and the unauthenticated `401` boundary. It uses main's local mock generation implementation and does not load a GPU model or contact Firebase. This is a runtime-permission check, not an authorized generation test.

Both Python backend images run as UID/GID `10001:10001`. Existing root-era bind mounts are prepared during rollout staging by a short-lived root container, before replacing the backend. `deploy/prepare_backend_storage.py` preserves host owners, assigns group `10001`, sets secrets directories/files to `0750`/`0640` and logs directories/files to `2770`/`0660`. It rejects symbolic links and special files. Credentials stay mounted read-only in the application. The updater checks that the new running backend UID is nonzero; rollback to an older image remains possible. No vLLM or Caddy runtime changes are made.

`sync-secrets.sh` applies the same permissions before startup. Source-based `make start-backend-*` uses `deploy/start-backend.sh`; direct `docker compose up` requires already-prepared bind mounts. The temporary helpers require Docker access; the long-running backend process does not run as root.

## Initialize a new VM from a Mac

You need the VM's public address, SSH access, and either `root` or passwordless `sudo`:

```bash
make init-vm-inference TARGET=root@203.0.113.10
make init-vm-main TARGET=ubuntu@203.0.113.20
```

The command:

1. sends the local `deploy/bootstrap.sh` over SSH without an interactive login;
2. installs Docker, Compose, Tailscale, and the service-specific stack;
3. installs the driver, NVIDIA Container Toolkit, and CDI for inference;
4. reboots the VM and waits for it to return;
5. verifies Docker, Tailscale, and GPU access from a container when applicable;
6. starts interactive Tailscale authorization and prints the private IP address.

To use a dedicated SSH key:

```bash
DOGLYAD_SSH_KEY=~/.ssh/gpu_vm \
  make init-vm-inference TARGET=root@203.0.113.10
```

Rerunning bootstrap is safe: healthy components are detected and skipped. Each run is recorded on the VM in `/var/log/doglyad-bootstrap.log`.

## Inference machine configuration

After initialization, create `/opt/doglyad/.env` on the GPU VM. `TAG` is the SHA of a successfully built image, and `INFERENCE_BACKEND_BIND` is the address returned by `tailscale ip -4`:

```dotenv
TAG=<git sha>
SERVED_MODEL_ID=google/medgemma-4b-it
VLLM_IMAGE=vllm/vllm-openai:v0.27.1@sha256:c2f3b1b964e47809b722b5e75b61b1e7b39a50f70388cf2bf2418f16a9f31da2
VLLM_MAX_MODEL_LEN=16384
VLLM_LIMIT_MM_PER_PROMPT=6
VLLM_MAX_NUM_SEQS=16
VLLM_GPU_MEMORY_UTILIZATION=0.90
VLLM_TENSOR_PARALLEL_SIZE=1
INFERENCE_BACKEND_BIND=<tailscale ip>
INFERENCE_BACKEND_PORT=8100
MAIN_TAILSCALE_IPS='["<development main IPv4>","<production main IPv4>"]'
```

Then run the following from the repository root on the Mac:

```bash
make sync-secrets-inference TARGET=USER@GPU_HOST
```

The script transfers the inference environment file and its configured Firebase credential and starts vLLM and the inference backend. The first run downloads the image and model weights, so it takes several minutes.

## GPU access policy

On each permitted main VM, run `tailscale ip -4`. Put those individual addresses in `MAIN_TAILSCALE_IPS` on each GPU that serves those nodes. The GPU's own address belongs in `INFERENCE_BACKEND_BIND`. Keep the published inference port on that address and leave vLLM ports internal to Docker. The API reads the TCP peer directly. A proxy or a tunnel must preserve the main node's identity or exit at an authorized main node.

In the Tailscale policy, restrict tag assignment to administrators. Assign `tag:doglyad-main` only to authorized main nodes and `tag:doglyad-gpu` to the corresponding GPUs. Merge the following entries into the existing policy. Remove any overlapping grant or legacy ACL that gives other nodes access to the GPU port. Replace the sample user with an existing ordinary tailnet user for the negative policy test. Match the port to `INFERENCE_BACKEND_PORT`. [Tailscale grants](https://tailscale.com/docs/reference/syntax/grants) · [Policy tests](https://tailscale.com/docs/reference/syntax/policy-file#tests)

```json
{
  "tagOwners": {
    "tag:doglyad-main": ["autogroup:admin"],
    "tag:doglyad-gpu": ["autogroup:admin"]
  },
  "grants": [
    {"src": ["tag:doglyad-main"], "dst": ["tag:doglyad-gpu"], "ip": ["tcp:8100"]}
  ],
  "tests": [
    {"src": "tag:doglyad-main", "proto": "tcp", "accept": ["tag:doglyad-gpu:8100"]},
    {"src": "ordinary-user@example.com", "proto": "tcp", "deny": ["tag:doglyad-gpu:8100"]}
  ]
}
```

For an existing GPU deployment, set the machine variable and install the updated Compose file (regenerate a profiled stack) before updating the inference image. Recreate the inference API with these settings. Verify the running API's port binding and that no vLLM engine publishes a port with `make check-infrastructure`. Exercise generation through both main environments after rollout. Update the peer list when replacing a main node.

## Connect the main backend to the GPU VM

First, verify the private route from the main VM. A `401` response means the network and service are reachable and App Check correctly rejected a request without a token:

```bash
curl --noproxy '*' -sS -o /dev/null -w '%{http_code}\n' \
  -X POST \
  -H 'Content-Type: application/json' \
  -d '{}' \
  http://<gpu tailscale ip>:8100/v1/generation
```

Only after that check, update the local `backend/main/secrets/inference_endpoints.json`:

```json
{
  "google/medgemma-4b-it": "http://<gpu tailscale ip>:8100"
}
```

The main backend appends the inference route. Existing mappings that still contain
the previous `/v1` endpoint are normalized at startup, so they can be migrated to
the base VM URL independently of deployment.

Apply the change to the development VM:

```bash
make sync-secrets-main-development TARGET=USER@MAIN_DEVELOPMENT_HOST
```

For production, use the environment-specific target:

```bash
make sync-secrets-main-production TARGET=USER@MAIN_PRODUCTION_HOST
```

For main, first fill the environment-specific pgBackRest, Yandex Disk OAuth and monitoring files described in [the database guide](database/README.md). `sync-secrets.sh` delivers the public main stack and only the selected environment credentials, then initializes PostgreSQL, a pre-migration backup, Alembic, all four main processes and the backup timers. Files are selected from the shared and selected profile settings. Configured Firebase, endpoint and Apple files enter the application mount. Backup credentials stay in `backup-source/`. Delivery verifies the transfer digest and validates the staged main configuration before switching the application directory. Backup settings already present on the VM are reused when omitted locally. The previous application directory moves to a private `.retired-secrets-*/secrets` directory outside the mount. After service verification, review the retired files, revoke obsolete credentials and remove the retired directory. The endpoint map is loaded when these processes start. A `401` response from both `/v1/application_config` and `/v1/ultrasound/report_generations` without a token confirms that the public stack is reachable and App Check is enforced after the update.

## Update all backend services

The local, Git-ignored `deploy/secrets/infrastructure.json` is the single fleet inventory.
It is private deployment configuration, not a credential store: SSH aliases, host
addresses, deployment directories and model assignments describe the fleet.
Passwords, tokens and private keys belong in separate secret files or the SSH agent.
The updater reads this inventory to decide which machines and model routes to check,
update and roll back. It does not discover missing hosts automatically.

The public [inventory template](infrastructure.example.json) shows two main targets
and a multi-model ARM64 DGX target. Its relative profile path is written for the
final location `deploy/secrets/infrastructure.json`; use actual SSH aliases and the
actual deployment directory. A single-model amd64 host uses its own `model` entry
instead. A file can be valid JSON and still describe an outdated fleet. Compare its
model/profile coverage with the main endpoint map before invoking the updater.

Keep the inventory out of Git. It must list both main environments and every inference host. New hosts reference a [host profile](inference/README.md) containing their model/engine list; existing single-model targets retain their `model` field. Keep its targets current; SSH aliases must exist on the machine running deployment, and direct SSH targets must support non-interactive authentication. Private keys and passwords belong outside this file. Check the inventory with `make check-infrastructure` before rollout.

```bash
make check-infrastructure
make update-infrastructure
```

These commands invoke `bash deploy/update-infrastructure.sh`. Requires local Python 3.10+, authenticated GitHub CLI with workflow-dispatch access, Docker CLI with GHCR access, and non-interactive SSH. VMs need Python 3, Docker Compose, curl, and write access to `/opt/doglyad`; inference also needs Tailscale. `--check` performs read-only readiness and private-route checks without starting a build.

Commit and push the intended code first. The script does not publish local changes. The updated `build.yml` with its `deployment_id` input must exist on GitHub before the first launch. It correlates a fresh build using a unique run title, requires all checks and main, inference and database publication jobs to succeed, verifies each target architecture, and deploys the resulting digests. A branch change before dispatch aborts deployment. Build wait defaults to one hour (`--build-timeout` in seconds).

Inventory targets default to `architecture: amd64` and `directory: /opt/doglyad`.
Profile-based targets derive architecture and all model IDs from `profile`, whose
path is relative to the inventory file. One target can contain several local engines
and one shared backend. For DGX use `profile: ../inference/profiles/dgx-spark.json`
and `directory: /opt/doglyad/inference`, after applying the generated stack.
Do not duplicate `model` or `models` alongside `profile`. A model ID must remain
unique across the fleet; replica balancing is not implemented.

Legacy inference targets also support `architecture: arm64` and separate,
non-overlapping directories on one SSH host. Each directory has its own Compose
file, `.env`, secrets and logs. Locks, snapshots, updates and rollback are scoped
to that directory. The workflow builds
and checks inference on native amd64 and ARM64 runners before publishing its
multi-platform manifest. Main remains amd64.

```bash
make update-infrastructure INFRASTRUCTURE_INVENTORY=/path/to/infrastructure.json INFRASTRUCTURE_REF=master
```

To update only main-development and main-production, including when the GPU VM is off:

```bash
make check-infrastructure INFRASTRUCTURE_SCOPE=main
make update-infrastructure INFRASTRUCTURE_SCOPE=main
```

This selects the explicit `--scope main` mode. The full inventory is still validated and its model IDs are used to check the new main image against existing endpoint mappings. Only the two main VMs are contacted, locked, staged, updated and, if necessary, rolled back. Main container, environment, image and App Check checks remain enabled; inference availability and private-route checks are skipped and reported as unverified. All image checks/publications still run, including the database recovery check, but only the main application images are updated. The default scope is `all`.

All targets are preflighted, locked and snapshotted; all images are staged before container replacement. The order is inference backends, development main, production main. For main, the updater stops all four application processes, takes a full backup and runs the new image’s Alembic migrations before recreating the API, report worker, payment gateway and subscription worker. PostgreSQL, Caddy, all configured vLLM engines, weights, secrets, OS packages, and deployed Compose files are preserved. Initial main setup must already be complete; see [database operations](database/README.md). Inference preflight checks actual backend routes, every engine's served model ID, health and private ports. Profile targets also verify the generated files against the inventory profile. The new machine `TAG` contains `<commit-sha>@sha256:<digest>`, supported by the existing Compose image references. Generated stacks use the updated `INFERENCE_BACKEND_IMAGE` instead.

The single update path is `make update-infrastructure` → `deploy/update-infrastructure.sh` → `deploy/update_infrastructure.py` → `deploy/update_remote.py` over SSH. The local Python module coordinates Actions and rollout; the remote helper owns container changes and rollback for both roles. Use the `update-infrastructure` skill for updates, and `configure-vm` for provisioning/readiness. `sync-secrets.sh` is only for delivering changed secrets or initial startup.

Review API compatibility and required migrations before launch. Shared inference affects production immediately; container recreation can interrupt requests. This is not a zero-downtime or atomic fleet deployment. The script validates new model catalogs against existing mappings and rejects mapped models omitted from the inventory, but it cannot discover unlisted unused VMs. Checks verify actual image IDs, stable containers, unchanged companions, private routes, and expected HTTP 401 responses. They do not prove successful report generation.

### Recovery

On rollout failure, further updates stop and all attempted targets are rolled back in reverse order, including the target whose SSH response was lost. Rollback restores the machine `.env` and recreates all applicable application processes from their saved local image IDs only when the database revision is unchanged and migration execution has a known result. After an applied or interrupted migration, writers remain stopped and the lock/snapshot are retained for explicit recovery. No automatic database downgrade or restore is attempted. Snapshots remain in `/opt/doglyad/.deploy-<release-id>/`; keep them private. Images/volumes are not pruned.

After a rollout failure, persistent locks are retained even if rollback reports success. Inspect every affected VM and verify images against `state.json`, configuration, containers, and routes. Ensure no remote operation is still running. The lock directory is `.infrastructure-update-lock`, with the release ID in `owner`; `.infrastructure-operation-lock` is a separate advisory-lock file and must not be deleted.

The remote helper accepts recovery actions using the original release ID and inventory target, for example (replace placeholders):

```bash
ssh -o BatchMode=yes GPU_SSH_ALIAS 'python3 - '\''{"action":"rollback","release":"RELEASE_ID","target":{"role":"inference","ssh":"GPU_SSH_ALIAS","model":"MODEL_ID"}}'\''' < deploy/update_remote.py
```

After checking recovery, use the same command with `"action":"unlock"` on each prepared target. For main targets use the inventory's development/production role. Ownership and operation locks are checked. Never clear another rollout's lock. A killed process or unreachable VM may require manual recovery; the script cannot guarantee rollback over a broken SSH connection. A restored mutable old tag may have moved: the saved image ID and rollback override in the snapshot identify the actual recovered image.

New snapshots retain `target.json` with the normalized model/engine mapping.
For profile-based recovery, specify the original role and deployment directory;
the helper loads the recorded target, including all engines, from the snapshot.
Changing generated Compose, profile or server configuration during rollout
blocks update/rollback before replacement. Restore the intended files deliberately
before retrying; the helper does not overwrite another configuration change.

The entry point supports the full inventory and the two-main scope above. Other partial rollouts, explicit historical-SHA releases, database recovery after schema changes, and platform upgrades require a separate plan; there are no flags for these operations.

Local tests, without GitHub/VM access:

```bash
python3 -m unittest discover -s deploy/test -p 'test_update*.py'
bash -n deploy/update-infrastructure.sh
```

## Cloud-init alternative

When the provider supports user data, attach one of these files while creating the VM:

- `deploy/cloud-init/main.yaml`;
- `deploy/cloud-init/inference.yaml`.

Both call the same `bootstrap.sh`. If the provider does not support user data, use the local `make init-vm-*` command; the resulting machine configuration is the same.

Python HTTP timeouts and request policies are baked into each backend image in `config/server.json` (main uses its selected environment directory). The default operation deadlines are 130 seconds for main → inference and 120 seconds for inference → vLLM; the latter includes capacity queue waiting. Environment files retain secrets and machine addresses.
