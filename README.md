# bahmni-core fork

This fork carries upstream raxacore. It is not a personal product account.

## 3.1 Project Introduction

- **Name:** bahmni-core
- **What it does:** Hosts services required by RaxaEMR on OpenMRS, including `PatientListService`.
- **Intended purpose:** Upstream core REST services. Personal billing work is the separate recovery patch, not this module.
- **Target users:** OpenMRS and RaxaEMR implementers.
- **Current development status:** Fork present. A personal delta on `master` is not recorded.
- **Repository:** https://github.com/legittechie/bahmni-core
- **Demo:** Not available
- **Further documentation:** Not available

## 3.2 Problem Statement

- RaxaEMR needs core REST services on OpenMRS.
- That problem and the module are upstream.
- The module is not original work.

## 3.3 Proposed Solution

- An upstream module with `api/`, `omod/`, and `pom.xml`.
- `PatientListService` is the named service.
- `DrugInventory.java` is at the root. Its behavior is not recorded.

## 3.4 Current Development Status

### Overall status

Upstream fork. A build is not recorded.

### Implemented capabilities

| Feature | Description | Implementation Status | Verification |
|---------|-------------|----------------------|--------------|
| Raxacore services | REST services for RaxaEMR, including `PatientListService` | Implemented | Not Tested |
| Personal billing version pin | On branch `billing-2.5.x` at `a68ff5f5c`. Not part of this `master` account | Partial | Not Tested |

### Working functionality

An OpenMRS build. A personal application is not claimed.

### Incomplete functionality

The personal billing recovery commit is not this branch. It lives in `bahmni-core-billing-recovery`.

### Verification summary

- Implemented in source code: upstream module files.
- Successfully tested: Not recorded.
- Successfully deployed: Not recorded.
- Used in a real-world setting: Not recorded for this fork.
- Supported by measured results: Not recorded.

## 3.5 Technical Architecture

- **Technology stack:** Java, Maven, OpenMRS.
- **Major components:** `api`, `omod`, `pom.xml`.
- **Application architecture:** An OpenMRS module. Internal class design is not recorded.
- **Service interactions:** REST services for RaxaEMR. Endpoints are not listed.
- **Data flow:** Not recorded.
- **APIs and external integrations:** OpenMRS and webservices.rest are the allowed dependencies.
- **Database and storage:** OpenMRS. Not recorded beyond that.
- **Deployment:** Not recorded.
- **Security and authentication:** Not recorded.

### Diagram

Not recorded.

## 3.6 Current Impact and Results

| Metric | Current Result |
|--------|----------------|
| Users / Customers | Not Measured |
| Usage / Transactions | Not Measured |
| Revenue | Not Measured |
| Processing Performance | Not Measured |
| Accuracy / Reliability | Not Measured |

## 3.7 Current Limitations and Open Challenges

- The fork account is the upstream module.
- Personal commits belong on their own branches before they are described as current `master`.
- A build is not recorded.

## 3.8 Future Directions and Development Roadmap

Proposed, not an approved commitment.

### A. Product direction

Upstream raxacore stays upstream. Personal billing work stays in the recovery account.

### B. Planned features and improvements

| Planned Work | Expected Benefit | Priority | Status |
|--------------|------------------|----------|--------|
| List only the commits on this fork that are not upstream | Ownership stays accurate | High | Proposed |

### C. Technical improvements

None for the upstream module.

### D. Development milestones

1. Objective: list commits on this fork that are not upstream. Work: compare remotes. Outcome: a personal row, or the version-pin row stays off `master`. Acceptance: SHAs named. Effort: Unknown. Status: Not started.

### E. Longer-term opportunities

None.

## 3.9 Scalability and Performance

Upstream OpenMRS capacity. Not measured here.

## 3.10 Setup and Execution Instructions

```bash
git clone https://github.com/legittechie/bahmni-core.git
cd bahmni-core
```

Build with the project's Maven instructions. No personal run path is added.

## 3.11 Contribution and Engineering Notes

- Fork of an OpenMRS module. `PatientListService` is upstream.
- A separate patch repository holds the billing recovery commit.
- OpenMRS is third-party.

## 3.12 Project Status and Update History

| Date | Update | Outcome |
|------|--------|---------|
| 2026-12-04 | Current account written | Completed |

**Latest documentation update:** 2026-12-04
