# System Design – Login and Authentication System

> **Note:** This Mermaid diagram is a **reference architecture** to help construct the actual Data Flow Diagram (DFD) inside OWASP Threat Dragon. It is not a substitute for creating the diagram and running the practical inside Threat Dragon.

## Data Flow Diagram Reference

```mermaid
flowchart TD
    U[User]

    subgraph TB[Application Trust Boundary]
        P((Login Application))
        D[(User Database)]
    end

    U -->|Login Credentials| P
    P -->|Authentication Query| D
    D -->|User Record| P
    P -->|Login Response| U
```

## Components and Trust Boundary

| Element | Threat Dragon Component | Placement | Role |
|---|---|---|---|
| `User` | External Entity / Actor | Outside Trust Boundary | Submits login credentials and receives login responses |
| `Login Application` | Process | Inside Trust Boundary | Processes credentials, validates authentication, and controls access |
| `User Database` | Data Store | Inside Trust Boundary | Stores user account records and credential hashes |
| `Application Trust Boundary` | Trust Boundary | Encloses `Login Application` and `User Database` | Separates untrusted external user input from internal application and storage components |

## Data Flows

| Source | Destination | Data Flow Name |
|---|---|---|
| `User` | `Login Application` | `Login Credentials` |
| `Login Application` | `User Database` | `Authentication Query` |
| `User Database` | `Login Application` | `User Record` |
| `Login Application` | `User` | `Login Response` |

*(This is a simplified authentication architecture designed for educational STRIDE threat modelling.)*
