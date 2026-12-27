
#### Project Overview:
This is a backend project for a multi tenant SaaS Platform where multiple organisations persist in the same database - this is the overall idea. There will be one super admin and a set of clients (organisations) - we are calling them as tenants, where one tenant cannot see / modify / fetch the data of the another tenant.
The backend codebase follow the DDD (Domain Driven Design) pattern using Java Spring Boot Maven project with multi modular structure.

There are four main modules:
1. platform-domain
2. platform-infrastructure
3. platform-api
4. platform-application

The dependency flow is as follows: 
**API** ---depends---> **INFRASTRUCTURE** ---depends---> **APPLICATION** ---depends---> **DOMAIN**


**A) Infrastructure Module:** This module mainly focuses on interacting with the external systems like Redis, Kafka (Messaging Queues - Communication), Database or any other communication protocols.


#### Acceptance Criteria:
- should be able to create multiple tenants.
- should be able to create multiple users under a tenant.
- should be able to suspend or deactivate a user under a Tenant.
- 



#### Types of Multi Tenant Strategies

**A) Shared Database & Shared Tables**

**B) Shared Database & Separate Schemas per Tenant**

**C) Different Databases per Tenant**

