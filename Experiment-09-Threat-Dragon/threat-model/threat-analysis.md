# Threat Analysis – Login and Authentication System (STRIDE)

> **Important Note:** The threats, severities, and mitigations below are **educational threat modelling findings** prepared for STRIDE analysis—they are **not** verified vulnerabilities discovered through penetration testing or actual generated Threat Dragon report outputs. Suggested severity levels are illustrative and should be adjusted based on the real system architecture, likelihood, and business impact.

## Identified Threats and Proposed Mitigations

### Threat 1 – Spoofing

- **Affected component:** Login Application
- **Threat title:** Unauthorized User Impersonation
- **Description:** An unauthorized person may attempt to authenticate using stolen credentials.
- **Suggested severity:** High
- **Mitigation:**
  - Implement multi-factor authentication (MFA).
  - Use secure authentication mechanisms.
  - Apply login rate limiting.

### Threat 2 – Tampering

- **Affected component:** `Login Credentials` data flow
- **Threat title:** Modification of Login Data
- **Description:** Authentication information may be modified while being transmitted over an insecure connection.
- **Suggested severity:** High
- **Mitigation:**
  - Use HTTPS and TLS.
  - Validate input on the server.
  - Protect communication integrity.

### Threat 3 – Repudiation

- **Affected component:** Login Application
- **Threat title:** Missing Authentication Audit Logs
- **Description:** Users may deny performing authentication-related activities if appropriate logs are unavailable.
- **Suggested severity:** Medium
- **Mitigation:**
  - Maintain authentication audit logs.
  - Record timestamps and relevant user identifiers.
  - Protect logs against unauthorized modification.
  - Never record plaintext passwords.

### Threat 4 – Information Disclosure

- **Affected component:** User Database
- **Threat title:** Exposure of Sensitive User Information
- **Description:** Sensitive account information may be exposed through unauthorized database access or insecure storage.
- **Suggested severity:** High
- **Mitigation:**
  - Hash passwords using a suitable password hashing algorithm such as Argon2id or bcrypt.
  - Restrict database access.
  - Protect sensitive information using appropriate encryption.

### Threat 5 – Denial of Service

- **Affected component:** Login Application
- **Threat title:** Excessive Authentication Requests
- **Description:** Excessive login requests may consume application resources and affect service availability.
- **Suggested severity:** Medium
- **Mitigation:**
  - Implement request rate limiting.
  - Monitor abnormal traffic.
  - Configure resource limits and appropriate traffic protection.

### Threat 6 – Elevation of Privilege

- **Affected component:** Login Application
- **Threat title:** Unauthorized Administrative Access
- **Description:** Weak authorization controls may allow a normal user to access administrative functionality.
- **Suggested severity:** High
- **Mitigation:**
  - Implement role-based access control (RBAC).
  - Apply the principle of least privilege.
  - Validate permissions on the server for every protected operation.

---

## Threat Analysis Summary

| ID | STRIDE category | Threat | Suggested severity | Proposed mitigation |
|---|---|---|---|---|
| T1 | Spoofing | User impersonation | High | MFA and secure authentication |
| T2 | Tampering | Modification of credentials | High | HTTPS and TLS |
| T3 | Repudiation | Missing audit logs | Medium | Protected audit logging |
| T4 | Information Disclosure | Sensitive data exposure | High | Password hashing and access control |
| T5 | Denial of Service | Excessive login requests | Medium | Rate limiting |
| T6 | Elevation of Privilege | Unauthorized admin access | High | RBAC and least privilege |

### Proposed Threat Summary

- **Total identified potential threats:** 6
- **High severity:** 4
- **Medium severity:** 2
- **Proposed mitigations:** 6
- **Verified implemented mitigations:** Not yet established

*(Keep threats marked as `Open` / not mitigated inside Threat Dragon unless the corresponding security controls have actually been implemented and verified.)*
