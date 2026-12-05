# Application Security Labs

- [Document access after assignment revocation](./document-access-lab) -
A Spring Boot integration test verifies that revoking a reviewer's assignment blocks a saved download link while the reviewer remains signed in.

- [Signed webhook verification](./signed-webhook-lab) - Can changing a committee decision from `REJECTED` to `APPROVED` alter a grant application's status?
- [Public health check configuration](./actuator-health-lab) - Can the grant portal report a simulated database outage without revealing the database hostname to anonymous clients?
