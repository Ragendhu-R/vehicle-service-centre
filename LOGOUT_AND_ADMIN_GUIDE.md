# Logout & Admin Features Guide

## What Was Added

### 1. **Logout Button**
- Available in the header of every authenticated user's dashboard
- Located in the **top-right corner** (red button)
- Clicking logout displays a confirmation dialog
- Upon confirmation, user returns to login screen

### 2. **User Role Display**
- Header now shows: `Welcome, [username] ([ROLE])`
- Role is either `SERVICE` or `CUSTOMER`
- Helps users identify their access level at a glance

### 3. **Service Admin Account** 
- Pre-configured service centre admin account created in database
- **Username:** `service`
- **Password:** `service123`
- **Role:** SERVICE (full access to all modules)

---

## How to Use

### **As Service Centre Admin**

1. **Login**
   - Username: `service`
   - Password: `service123`
   - Click "Login"

2. **Access Dashboard**
   - You'll see **4 tabs**: Customers, Vehicles, Services, Orders
   - Each tab provides full CRUD operations for that module

3. **Available Actions**
   - ✅ Manage customers (Add/Update/Delete)
   - ✅ Manage vehicles (Add/Update/Delete)  
   - ✅ Manage services (Add/Update/Delete)
   - ✅ Create orders
   - ✅ View/Delete orders

4. **Logout**
   - Click the red **"Logout"** button in top-right
   - Confirm when prompted
   - Redirected to login screen

---

### **As Customer**

1. **Register**
   - Click "Register" on login screen
   - Fill in: Name, Phone, Email, Address, Username, Password
   - Select **User Type: CUSTOMER**
   - Click "Register"

2. **Login with Registered Account**
   - Example: `johnd` / `pass123`
   - Click "Login"

3. **Access Dashboard**
   - You'll see **2 tabs**: My Vehicles, My Orders
   - Only your own data is visible
   - Cannot modify orders or vehicles (view-only)

4. **Actions & Restrictions**
   - ✅ View your vehicles
   - ✅ Add new vehicle to your profile
   - ✅ View your service orders
   - ❌ Cannot create orders
   - ❌ Cannot delete orders
   - ❌ Cannot manage other customers

5. **Logout**
   - Click the red **"Logout"** button in top-right
   - Confirm when prompted
   - Redirected to login screen

---

## Database Credentials

To manually verify accounts in the database:

```sql
-- Query all users
SELECT customer_id, name, username, user_type FROM Customer WHERE user_type IN ('CUSTOMER','SERVICE');

-- Result should show:
-- customer_id | name          | username | user_type
-- ---------   |               |          |
--      1      | Service Admin | service  | SERVICE
--      2      | John Doe      | johnd    | CUSTOMER
```

---

## Test Scenarios

### Scenario 1: Service Admin Workflow
1. Login as `service` / `service123`
2. Add a new customer
3. Add a vehicle for that customer
4. Create a service order
5. View order history
6. Logout successfully

### Scenario 2: Customer Workflow
1. Register new account
2. Login with registered credentials
3. Add a vehicle to your profile
4. View your vehicles (should see only your own)
5. View your orders (should be empty initially)
6. Logout successfully

### Scenario 3: Role Separation
1. Login as SERVICE (`service`)
2. Notice 4 tabs visible
3. Logout
4. Login as CUSTOMER (`johnd` or newly registered)
5. Notice only 2 tabs visible
6. Attempt to access management features (they're disabled/hidden)
7. Logout

---

## Logout Security

- Logout button is prominently displayed in red
- Confirmation dialog prevents accidental logouts
- Session data is cleared on logout
- User returns to clean login screen with no residual data

---

## Notes

- All login credentials are stored in the `Customer` table
- `user_type` column controls access level and UI presentation
- Existing customer records without login info are treated as `CUSTOMER` by default
- Service centre admin can only be changed by database admin
- To create another admin account, update `user_type` to `SERVICE` for that customer record

