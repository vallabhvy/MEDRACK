# MEDRACK

**MEDRACK** is a full‑stack, blockchain‑anchored medical records platform. It lets users securely upload medical documents to **IPFS** (via Pinata), permanently anchors each file's content identifier (**CID**) on an **Ethereum‑compatible blockchain** for tamper‑evidence, and runs an **explainable AI (BioBERT)** pipeline that reads clinical reports and predicts cognitive‑decline stages (Alzheimer's: `CN` / `MCI` / `AD`) with human‑readable explanations.

> This repository is a **monorepo** that brings together five independently runnable components: a Spring Boot API, a React client, a Foundry smart‑contract project, a small Node helper package, and a Python ML pipeline.

---

## Table of Contents

- [Architecture](#architecture)
- [Repository Structure](#repository-structure)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Environment Variables](#environment-variables)
- [Getting Started](#getting-started)
  - [1. Smart Contracts (`medrack-chain`)](#1-smart-contracts-medrack-chain)
  - [2. Backend API (`MedRack_Server`)](#2-backend-api-medrack_server)
  - [3. Frontend Client (`MedRack_Client2`)](#3-frontend-client-medrack_client2)
  - [4. ML Pipeline (`medrack_model`)](#4-ml-pipeline-medrack_model)
- [API Reference](#api-reference)
- [Smart Contract](#smart-contract)
- [Machine Learning Pipeline](#machine-learning-pipeline)
- [Data Flow](#data-flow)
- [Security Notes](#security-notes)
- [Troubleshooting](#troubleshooting)
- [License](#license)

---

## Architecture

```mermaid
flowchart LR
    subgraph Client["React Client (Vite + Tailwind)"]
        U[User] --> UI[Upload / Login / History UI]
    end

    subgraph Server["Spring Boot API (Java 21)"]
        AUTH[Auth + JWT]
        PIN[Pinata Service]
        BC[Blockchain Service - Web3j]
        HIST[Upload History]
        DB[(PostgreSQL)]
    end

    subgraph Chain["EVM Chain (Anvil / Polygon)"]
        SC[MedicalIPFS.sol]
    end

    subgraph IPFS["Pinata / IPFS"]
        CID[(File pinned by CID)]
    end

    subgraph ML["Python ML Pipeline"]
        BERT[BioBERT Inference]
        XAI[Explainability]
        REP[Patient Report]
        MDB[(PostgreSQL)]
    end

    UI -->|REST + JWT| AUTH
    UI -->|multipart upload| PIN
    PIN --> CID
    PIN --> BC
    BC --> SC
    PIN --> HIST --> DB
    UI -->|verify / latest CID| BC
    REP --> MDB
    BERT --> XAI --> REP
```

The backend is the orchestrator: on upload it pins the file to IPFS, records the CID on‑chain via the `MedicalIPFS` contract, and persists per‑user history in PostgreSQL. The ML pipeline runs independently to analyze clinical report text and produce explainable predictions.

---

## Repository Structure

```
MEDRACK/
├── MedRack_Server/          # Spring Boot backend (Java 21, Maven)
│   ├── src/main/java/org/example/
│   │   ├── controller/      # REST endpoints (auth, pinata, blockchain, history)
│   │   ├── service/         # Pinata, blockchain (Web3j), user, history services
│   │   ├── config/          # Security, CORS, blockchain config
│   │   ├── security/        # JWT filter + utilities
│   │   ├── entity/          # JPA entities (User, UploadHistory)
│   │   ├── repository/      # Spring Data JPA repositories
│   │   └── dto/             # Request/response DTOs
│   ├── src/main/resources/application.yml
│   └── pom.xml
│
├── MedRack_Client2/medrack1/client/   # React + Vite + Tailwind frontend
│   └── src/
│       ├── components/      # PinataUploader, UploadHistory, Navbar, Auth, ...
│       └── utils/auth.js    # token handling
│
├── medrack-chain/           # Foundry (Solidity) smart contracts
│   ├── src/MedicalIPFS.sol  # CID storage contract
│   ├── script/Deploy.s.sol  # deployment script
│   └── test/                # Forge tests
│
├── MedRackChain/            # Small Node.js helper package
│
├── medrack_model/model/     # Python BioBERT ML pipeline
│   ├── pipeline/            # inference, explainability, report_builder, db, utils
│   ├── models/              # (git-ignored) model weights & checkpoints
│   ├── datasets/            # (git-ignored) training/eval data
│   └── outputs/             # (git-ignored) generated per-RID results
│
├── .env.example            # environment variable template (copy per component)
├── .gitignore
└── README.md
```

> **Note:** Large/generated artifacts — Python virtualenv (`biobert_env`), model weights (`*.safetensors`, `*.pt`), datasets, pipeline `outputs/`, `node_modules/`, Maven `target/`, and Foundry `out/`/`cache/` — are intentionally **git‑ignored**. Clone the code, then install dependencies and provide model weights locally (see below).

---

## Tech Stack

| Layer            | Technologies |
|------------------|--------------|
| **Frontend**     | React 18, Vite 5, Tailwind CSS 3, Redux Toolkit, React Router, Firebase (auth key), Recharts, Sonner |
| **Backend**      | Java 21, Spring Boot 3.2 (Web, Security, Validation, Data JPA), Web3j 4.9, JJWT, Lombok |
| **Database**     | PostgreSQL |
| **Blockchain**   | Solidity `^0.8`, Foundry (Forge/Cast/Anvil), `forge-std` |
| **Storage**      | IPFS via Pinata |
| **Machine Learning** | Python, PyTorch, Hugging Face Transformers (BioBERT), SQLAlchemy |

---

## Prerequisites

Install the toolchains for the components you intend to run:

- **Java 21** and **Maven** (or the bundled `mvnw` wrapper)
- **Node.js 18+** and **npm**
- **PostgreSQL 14+**
- **Foundry** (`curl -L https://foundry.paradigm.sh | bash` → `foundryup`)
- **Python 3.10+** with `pip` (and a CUDA‑capable GPU is optional but faster for inference)
- A **Pinata** account (API key + secret)

---

## Environment Variables

Real `.env` files are **git‑ignored** and must never be committed. Use [`.env.example`](./.env.example) as the template and create a real `.env` in each component folder:

| Component | Path | Key variables |
|-----------|------|---------------|
| Backend | `MedRack_Server/.env` | `PINATA_API_KEY`, `PINATA_API_SECRET`, `RPC_URL`, `PRIVATE_KEY`, `CONTRACT_ADDRESS`, `DB_*` |
| Client  | `MedRack_Client2/medrack1/client/.env` | `VITE_APP_FIREBASE_API_KEY`, `VITE_APP_BASE_URL` |
| Contracts | `medrack-chain/.env` | `RPC_URL`, `PRIVATE_KEY` |
| ML | `medrack_model/model/.env` | `DATABASE_URL`, `MODEL_PATH`, `OUTPUT_DIR` |

The backend's `application.yml` reads Pinata credentials from the environment (`${PINATA_API_KEY:}` / `${PINATA_API_SECRET:}`); export them or provide a `.env` so they are available at runtime.

---

## Getting Started

Clone the repository first:

```bash
git clone https://github.com/vallabhvy/MEDRACK.git
cd MEDRACK
```

### 1. Smart Contracts (`medrack-chain`)

```bash
cd medrack-chain
forge install                 # pulls forge-std (git-ignored lib/)
forge build
forge test

# Run a local chain in a separate terminal:
anvil

# Deploy (uses .env RPC_URL + PRIVATE_KEY):
forge script script/Deploy.s.sol --rpc-url $RPC_URL --private-key $PRIVATE_KEY --broadcast
```

Copy the deployed contract address into the backend's `CONTRACT_ADDRESS` / `application.yml`.

### 2. Backend API (`MedRack_Server`)

1. Create the PostgreSQL database:

```sql
CREATE DATABASE "medrackDB";
```

2. Configure `MedRack_Server/.env` (Pinata keys, RPC, private key, contract address, DB credentials).
3. Run:

```bash
cd MedRack_Server
./mvnw spring-boot:run        # or: mvn spring-boot:run
```

The API starts on **http://localhost:8080**. JPA is set to `ddl-auto: update`, so tables are created automatically.

### 3. Frontend Client (`MedRack_Client2`)

```bash
cd MedRack_Client2/medrack1/client
npm install
npm run dev                    # Vite dev server
```

Set `VITE_APP_BASE_URL` in the client `.env` to point at the backend.

### 4. ML Pipeline (`medrack_model`)

```bash
cd medrack_model/model
python -m venv biobert_env
# Windows:  biobert_env\Scripts\activate
# macOS/Linux: source biobert_env/bin/activate

pip install torch transformers sqlalchemy psycopg2-binary

# Provide model weights at MODEL_PATH (a fine-tuned BioBERT checkpoint),
# then initialize the DB and run the pipeline:
python pipeline/db.py                 # create tables
python pipeline/run_pipeline.py       # interactive: enter an RID to process
```

> Model weights and datasets are not stored in git. Point `MODEL_PATH` at your local fine‑tuned BioBERT directory (see `pipeline/inference.py`).

---

## API Reference

Base URL: `http://localhost:8080`

### Auth — `/api/auth`
| Method | Path | Body | Description |
|--------|------|------|-------------|
| `POST` | `/register` | `{ username, password }` | Register a new user |
| `POST` | `/login` | `{ username, password }` | Returns a JWT `{ token }` |

### Pinata / Upload — `/api/pinata` (JWT recommended)
| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/upload` | Multipart `file` (≤100MB) → pins to IPFS, stores CID on‑chain, saves history. Returns `{ ipfsHash, txHash }` |
| `GET`  | `/test` | Checks Pinata connectivity |
| `GET`  | `/health` | Service health check |

### Blockchain — `/api/blockchain`
| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/cid/latest` | Latest CID recorded on‑chain (+ gateway URL) |
| `GET` | `/verify?cid=<cid>` | Verifies a CID exists on‑chain for the wallet |

### History — `/api/history` (JWT required)
| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/my` | Returns the authenticated user's upload history |

Authenticated requests use a Bearer token: `Authorization: Bearer <jwt>`.

---

## Smart Contract

`medrack-chain/src/MedicalIPFS.sol` is a minimal, gas‑efficient registry mapping each wallet address to a list of `(cid, timestamp)` records:

```solidity
contract MedicalIPFS {
    struct Record { string cid; uint256 timestamp; }
    mapping(address => Record[]) public records;

    function storeCID(string memory _cid) public;                 // append a CID
    function getCIDs(address user) public view returns (Record[] memory);
}
```

The backend's `BlockchainService` (Web3j) calls `storeCID` on each upload and reads records for verification.

---

## Machine Learning Pipeline

Located in `medrack_model/model/pipeline/`. Given a report ID (`RID`), `run_pipeline.py`:

1. **Loads** the clinical report text (`utils.load_report_text`).
2. **Infers** an Alzheimer's stage with a fine‑tuned **BioBERT** classifier — labels `CN` (cognitively normal), `MCI` (mild cognitive impairment), `AD` (Alzheimer's disease) — with a confidence score (`inference.py`).
3. **Explains** the prediction by surfacing the top contributing tokens (`explainability.py`).
4. **Generates** a patient‑friendly report (`report_builder.py`).
5. **Persists** results as JSON/text under `outputs/xai/<RID>/` and into PostgreSQL (`db.py`, table `patient_results`).

---

## Data Flow

1. User logs in on the React client and receives a JWT.
2. User uploads a medical file → backend pins it to IPFS (Pinata) and gets a **CID**.
3. Backend records the CID on the **MedicalIPFS** smart contract (tamper‑evidence) and saves upload history in PostgreSQL.
4. User can later **verify** any CID or fetch the **latest** CID from the chain.
5. Separately, clinical report text is processed by the **BioBERT** pipeline to produce an explainable prediction and a patient report.

---

## Security Notes

- **Never commit secrets.** All `.env` files are git‑ignored. Rotate any credentials that may have been exposed previously (Pinata keys, RPC/API keys, wallet private keys, Firebase keys).
- The default blockchain values in `application.yml` (`account`, `private-key`, `contract-address`) are the well‑known **Anvil local test** values — replace them for any non‑local deployment.
- Treat wallet **private keys** with extreme care; use a dedicated deployer key with minimal funds and never reuse a personal wallet.
- The Firebase web API key in the client is a public identifier, but still keep it in `.env` and restrict it via Firebase console settings.

---

## Troubleshooting

- **Push/clone is huge or fails:** ensure the git‑ignored artifacts (`models/`, `biobert_env/`, `outputs/`, `node_modules/`, `target/`, `out/`) are not tracked. They are excluded by the root `.gitignore`.
- **Backend can't reach Pinata:** confirm `PINATA_API_KEY` / `PINATA_API_SECRET` are exported and hit `GET /api/pinata/test`.
- **On‑chain writes fail:** verify `RPC_URL`, `PRIVATE_KEY`, and `CONTRACT_ADDRESS` match a running chain and a deployed contract.
- **ML model won't load:** set `MODEL_PATH` to a valid local BioBERT checkpoint directory.

---

## License

No license file is currently included. Add a `LICENSE` file to declare usage terms before distributing.
