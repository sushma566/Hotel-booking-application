# StayBook Hotel Booking
Java 17, Spring Boot 3.4.5, JWT, JPA, H2/MySQL, React/Vite.
## VS Code
Install Java 17+, Maven, Node.js 20+ and Java Extension Pack. Open this folder (contains pom.xml). Terminal 1: `mvn spring-boot:run`. Terminal 2: `cd frontend`, `npm install`, `npm run dev`. Open http://localhost:5173. Backend port 8085. Demo accounts customer, staff, admin all use Demo@123. Change demo credentials and secret before any deployment; this is local learning software only.
## MySQL optional
Create database hotel_booking. Set MYSQL_USER and MYSQL_PASSWORD environment variables and run `mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"`. Default H2 persists under data/.
## Architecture
React -> Vite proxy -> Spring Security JWT -> Api -> BookingService -> JPA repositories -> database. Room row is locked inside transaction before checking date overlap and inserting booking. Dates use half-open intervals [arrival,departure). Cancellation restores availability by excluding cancelled bookings. Staff can check in/out. Admin can add rooms and list users via API. Public room list and search; availability enforced at booking time.
## Test
Login customer, book room for future dates, try same room and overlapping dates again: HTTP 409. Try adjacent dates: success. Cancel and rebook. Login staff to check in/out. Login admin to add room. For concurrency use two parallel POST requests with same room and dates, bearer token from POST /api/auth/login; expect one success and one 409 for previously unbooked dates.
## APIs
POST /api/auth/register and /api/auth/login {username,password}; GET /api/rooms; POST /api/bookings {roomId,arrival,departure}; GET /api/bookings; POST /api/bookings/{id}/cancel; GET /api/staff/bookings; POST /api/staff/bookings/{id}/status {status}; POST /api/admin/rooms {hotel,number,type,price}; GET /api/admin/users. Protected requests require Authorization: Bearer TOKEN.
## Limitations
Local demo, no payments, no email, no production hardening, no dedicated date availability search endpoint or reports. Build and integration tests not executed in generation environment.
