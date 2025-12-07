We are building a Dynamic Input Service that accepts input requests from a workflow engine, exposes endpoints for clients (front-end UIs) to fetch the form schema and submit form data, encrypts submitted data using envelope encryption with a requestor-supplied public key, and returns encrypted payloads back to the workflow engine.

This service does not render UI — it is an API-only backend.

It supports:

Dynamic form schema retrieval

JSON Schema-based validation of submitted data

Cryptographically signed form-access tokens

Post-quantum–safe and classical envelope encryption schemes

Zero-knowledge-at-rest storage

Enforced TTL for submitted data

PostgreSQL persistence

JPA entity modeling

Standard Spring Boot architecture

We’re using a Spring Initializr project that includes:

Spring Web

Spring Data JPA

PostgreSQL Driver

Spring Boot Actuator

Java 21 (preferred)

🟦 What the Service Does (High-Level Functional Requirements)
1. Input Request Creation (from workflow engine)

Endpoint: POST /exchanges

The workflow engine sends:

exchangeId (string)

schema (JSON Schema object)

instructions (string)

publicKey (base64 string or structured PQC key container)

encryptionScheme (string enum)

ttl (ISO-8601 duration or timestamp)

accessMode (PUBLIC_LINK or AUTH_REQUIRED)

The service must:

Validate the encryption scheme

Validate the public key matches the scheme

Generate a form-access token (signed using service signing key)

Store the exchange record in PostgreSQL

Return the token + a URL for accessing the form

2. Form Retrieval (UI layer)

Endpoint: GET /forms/{exchangeId}
Requires: valid form-access token (token=... URL param)

The service must:

Validate token signature

Ensure token is unexpired

Ensure exchange TTL has not expired

Return schema + instructions

3. Form Submission (UI layer)

Endpoint: POST /forms/{exchangeId}/submit

The service must:

Validate token again (optional but recommended)

Validate JSON body matches stored JSON Schema

Generate a random symmetric key (AES-256)

Encrypt the plaintext values using AES-GCM

Encrypt the symmetric key using the requestor’s public key

Store ciphertext, encryptedKey, iv, tag, expiry

Mark exchange as COMPLETED

4. Result Retrieval (workflow engine)

Endpoint: GET /exchanges/{exchangeId}/result

The service must:

Return encrypted payload + encrypted symmetric key

Never return plaintext

Enforce TTL policies

Support returning metadata only

🟦 Core Entities to Generate

Claude should create JPA entities such as:

ExchangeEntity

id (UUID or string)

schema (JSON)

instructions (TEXT)

publicKey (TEXT or JSON)

encryptionScheme (ENUM)

accessMode (ENUM)

formAccessTokenId (string or UUID)

expiresAt (timestamp)

createdAt

updatedAt

status (ENUM: AWAITING_INPUT, COMPLETED, EXPIRED)

EncryptedSubmissionEntity

exchangeId

ciphertext (BYTEA or TEXT)

encryptedKey (BYTEA or TEXT)

iv

tag

submittedAt

expiresAt

FormAccessToken

Not stored as plaintext token

Store metadata only:

id or kid

exchangeId

expiresAt

🟦 Key Services Claude Should Generate
1. TokenService

Generates signed tokens for form access

Validates token signatures

Uses Ed25519 or HMAC-SHA256

Supports key rotation via a kid header field

2. EncryptionSchemeRegistry

Maps encryption scheme names → strategy handlers

Provides validation for public keys

Provides envelope-encryption functions

3. ExchangeService

Creates exchanges

Validates schemas

Issues form-access tokens

Manages TTL and status transitions

4. SubmissionService

Validates submitted JSON against schema

Encrypts plaintext

Stores encrypted results

Invalidates tokens if necessary

Enforces TTL

5. RetrievalService

Provides encrypted payloads for workflow engine retrieval

🟦 Configuration & Secrets

Claude should create configuration placeholders for:

formservice.signing.private-key
formservice.signing.public-key
formservice.token.ttl-default
formservice.encryption.default-scheme


These will be injected into:

TokenService

AccessTokenVerifier

Use Spring @ConfigurationProperties.

🟦 What Code Claude Should Produce First

Ask Claude Code to generate:

✔ Folder Structure

controller/

service/

repository/

entity/

crypto/

config/

exception/

✔ Initial Entities

ExchangeEntity

EncryptedSubmissionEntity

✔ Initial Controllers

ExchangeController with POST /exchanges

FormController with token-validated GET /forms/{id} and POST /forms/{id}/submit

✔ Token signing & validation scaffolding

Ed25519 recommended

Generate service keys for now (placeholder)

✔ EncryptionScheme enum + stub handlers

Claude shouldn’t implement crypto fully yet, but must define interfaces.

✔ Repositories

JPA repositories for the two entities.

✔ Validation & Error Handling

Global exception handler
DTO validation
JSON Schema validator integration (via Everit or networknt library)

🟦 Important Notes Keep in Mind

Do NOT implement the full cryptographic algorithms yet — just stub the interfaces and call them out as TODOs.

Persistence must use PostgreSQL migrations (Flyway or Liquibase).

Token verification must use proper HTTP standards (return 404 on invalid token to avoid leaking existence).

All encryption must be envelope-based (AES-GCM + requestor public key to wrap AES key).

The service itself never has the requestor's private key — ever.

Schema validation should be pluggable.