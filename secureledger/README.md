# SecureLedger

A small Spring Boot banking-style API, built chapter by chapter to demonstrate application security: **break it, fix it, prove the fix with tests, write it up**.

> ⚠️ Contains intentionally vulnerable code at tagged checkpoints (`chN-vulnerable`)
> 
> Tags like `ch1-vulnerable` and `ch1-fixed` mark the deliberately insecure and the remediated state of each chapter. Compare them with `git diff ch1-vulnerable ch1-fixed`.
> 
> Never deploy those versions. Run locally only.

Write-ups: https://www.nowakpawel.com (links added per chapter below)

## Stack
Java 21 · Spring Boot 3 · Spring Security · Keycloak · Docker · minikube · GitHub Actions · Trivy / Syft / Cosign / Kyverno (later chapters)

## How each chapter works
1. Theory
2. Vulnerable version (tag)
3. Exploit it (documented)
4. Fix
5. Automated tests proving the fix
6. Blog + LinkedIn post

## Roadmap

### Chapter 1: Web boundaries & untrusted input
- [x] Vulnerable transfer API + client-side-only validation (`ch1-vulnerable`)
- [x] Attack script + vulnerable-state results (`docs/ch1/attacks.sh`)
- [x] Same script re-run against the fixed version
- [x] Fix: Bean Validation, business rules in service layer, safe error handling
- [x] Tests proving each attack fails (`ch1-fixed`)
- [x] Post published: [Night 1: Input validation is not security](https://nowakpawel.github.io/posts/Input-validation-is-not-security/)

### Chapter 2: Identity & delegated access
- [ ] Keycloak in Docker Compose, realm configured
- [ ] Spring Boot as OAuth 2.0 resource server (validate issuer, audience, expiry)
- [ ] Authorization Code + PKCE client; exact-match redirect URIs
- [ ] Token replay demo; DPoP (if supported by Keycloak version)
- [ ] Post published: _link_

### Chapter 3: Secure coding
- [ ] IDOR/BOLA exploit and fix (ownership enforced at method and data layer)
- [ ] SQL/JPQL injection incl. `ORDER BY`; fix with parameters + allow-list
- [ ] SSRF via URL-fetch feature; fix with scheme/IP validation; no redirects
- [ ] PII leaking into logs; masking + safe exception handling
- [ ] Post published: _link_

### Chapter 4: Container & cluster isolation (local, minikube)
- [ ] Hardened image (non-root, minimal base) and pod securityContext
- [ ] NetworkPolicy default-deny (minikube started with a policy-enforcing CNI)
- [ ] Least-privilege ServiceAccount; runtime detection (Falco)
- [ ] Post published: _link_ (AWS EKS/Bottlerocket/Pod Identity/GuardDuty covered as theory only)

### Chapter 5: Supply chain & CI/CD
- [ ] GitHub Actions pipeline: SAST, SCA, IaC scan, image scan
- [ ] SBOM generated; image signed (Cosign); Kyverno rejects unsigned image
- [ ] Planted vulnerable dependency caught by the pipeline
- [ ] Post published: _link_

### Chapter 6: Zero Trust & threat modeling
- [ ] STRIDE analysis of this system (data-flow diagram + threat table)
- [ ] Incident response runbook
- [ ] EU regulatory mapping (GDPR Art. 32, NIS2, Cyber Resilience Act)
- [ ] Post published: _link_

## Known issues
See [docs/ch1/findings.md](docs/ch1/findings.md). Tracked, intentionally, not fixed yet 

## Running locally
`./mvnw spring-boot:run`