# ER Diagram

```mermaid
erDiagram
    USERS ||--o{ APPOINTMENTS : creates
    USERS ||--o{ PAYMENTS : receives
    USERS ||--o{ REPORTS : generates
    USERS ||--o{ AUDIT_LOGS : writes

    PATIENTS ||--o{ APPOINTMENTS : books
    PATIENTS ||--o{ BILLS : billed_for
    PATIENTS ||--o{ BEDS : occupies

    DOCTORS ||--o{ APPOINTMENTS : attends

    APPOINTMENTS ||--o{ BILLS : generates
    BILLS ||--o{ PAYMENTS : paid_by

    MEDICINES ||--|| INVENTORY : stocked_in

    WARDS ||--o{ BEDS : contains

    USERS {
        bigint id PK
        string username
        string full_name
        string password_hash
        string role
        boolean active
    }
    PATIENTS {
        bigint id PK
        string patient_code
        string full_name
    }
    DOCTORS {
        bigint id PK
        string doctor_code
        string full_name
        string specialization
    }
    APPOINTMENTS {
        bigint id PK
        string appointment_no
        date appointment_date
        time appointment_time
    }
    BILLS {
        bigint id PK
        string bill_no
        decimal total_amount
        string status
    }
    PAYMENTS {
        bigint id PK
        decimal amount
        string payment_mode
    }
    MEDICINES {
        bigint id PK
        string medicine_code
        string medicine_name
    }
    INVENTORY {
        bigint id PK
        int quantity_in_hand
        int reserved_quantity
    }
    STAFF {
        bigint id PK
        string staff_code
        string designation
    }
    WARDS {
        bigint id PK
        string ward_code
        string ward_name
    }
    BEDS {
        bigint id PK
        string bed_no
        string status
    }
    REPORTS {
        bigint id PK
        string report_name
        string report_type
    }
    AUDIT_LOGS {
        bigint id PK
        string action
        string entity_name
    }
```
