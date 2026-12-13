# Repository settings

This mirror records verified settings for [Tyr-Development/Tyr-Economy](https://github.com/Tyr-Development/Tyr-Economy) after its transfer. The [administrator readback](https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314) covers repository identity, release safeguards, Actions policy and the queue. GitHub remains authoritative.

Protect Main 28790561 applies to `refs/heads/main` with no bypass actors. It requires pull requests and strict GitHub Actions checks from app 15368 for `compile-and-test`, which depends on `module / verify`. It blocks force pushes and deletion. Native queue merges preserve ancestry. See [integration operations](INTEGRATION-OPERATIONS.md) for admission, cancellation and verification.

The legacy controller is disabled. The existing release flag and immutable assets remain separate from release authorization. The `tyr-release` environment allows only the literal branch `main`. Its administrator bypass setting is independent of branch protection. Workflow 442388058 is the legacy controller, 442270287 handles dispatch and 439761064 handles releases. Selected Actions patterns are recorded in order, comma-separated or individually numbered when the list exceeds the scalar limit.

<!-- tyr-settings:begin -->
```json
{
  "repository": "Tyr-Development/Tyr-Economy",
  "schema": 1,
  "settings": {
    "actions.setting.allowed_actions": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "selected",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "actions.setting.can_approve_pull_request_reviews": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": false,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "actions.setting.default_workflow_permissions": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "read",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "actions.setting.enabled": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": true,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "actions.setting.github_owned_allowed": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": true,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "actions.setting.patterns_allowed_1": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "gradle/actions/*",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "actions.setting.patterns_allowed_2": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "heatwaveqc/Tyr-Development-Standards/.github/workflows/standalone-module-ci.yml@d2c0c3bf339dc53b7a30ef6e0a99a45ca74f795c",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "actions.setting.patterns_allowed_3": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "heatwaveqc/Tyr-Development-Standards/.github/workflows/module-release.yml@4f703dae5f256dcbe6b8482744ef37dceed1c79f",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "actions.setting.patterns_allowed_4": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "heatwaveqc/Tyr-Development-Standards/.github/workflows/module-dispatch.yml@4f703dae5f256dcbe6b8482744ef37dceed1c79f",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "actions.setting.patterns_allowed_count": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": 4,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "actions.setting.verified_allowed": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": false,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "actions.setting.workflow_439761064_state": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "active",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "actions.setting.workflow_442270287_state": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "active",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "actions.setting.workflow_442388058_state": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "disabled_manually",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "actions.variable.TYR_NATIVE_INTEGRATION_ENABLED": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "false",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "actions.variable.TYR_RELEASE_ENABLED": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "true",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "environment.tyr-release.setting.branch_name": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "main",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "environment.tyr-release.setting.branch_type": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "branch",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "environment.tyr-release.setting.can_admins_bypass": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": true,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "environment.tyr-release.setting.custom_branch_policies": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": true,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "environment.tyr-release.setting.id": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": 29698217717,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "environment.tyr-release.setting.protected_branches": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": false,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.allow_auto_merge": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": true,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.allow_merge_commit": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": true,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.allow_rebase_merge": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": true,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.allow_squash_merge": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": true,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.default_branch": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "main",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.delete_branch_on_merge": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": true,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.full_name": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "Tyr-Development/Tyr-Economy",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.id": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": 1479774777,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.immutable_releases": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": true,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.merge_queue_check_response_timeout_minutes": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": 30,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.merge_queue_enabled": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": true,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.merge_queue_grouping_strategy": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "ALLGREEN",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.merge_queue_max_entries_to_build": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": 2,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.merge_queue_max_entries_to_merge": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": 2,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.merge_queue_merge_method": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "MERGE",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.merge_queue_min_entries_to_merge": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": 1,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.merge_queue_min_entries_to_merge_wait_minutes": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": 0,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.owner_id": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": 365746652,
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    },
    "repository.visibility": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/135#issuecomment-7679272415",
      "evidence": "https://github.com/Tyr-Development/Tyr-Economy/issues/9#issuecomment-7680028314",
      "kind": "nonsecret",
      "value": "public",
      "verified_at": "2026-12-13T20:44:25Z",
      "verified_by": "heatwaveqc",
      "workstream": "Tyr-Economy organization migration and native queue, Standards #135"
    }
  }
}
```
<!-- tyr-settings:end -->
