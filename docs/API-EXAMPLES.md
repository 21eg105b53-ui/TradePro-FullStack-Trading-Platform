# API examples

Register:
```http
POST /api/auth/register
Content-Type: application/json
{"name":"A User","email":"a@example.com","password":"StrongPass123!"}
```
Use returned token as `Authorization: Bearer <token>`.

Place a simulated market order:
```http
POST /api/orders
Authorization: Bearer <token>
Content-Type: application/json
{"symbol":"RELIANCE","side":"BUY","quantity":2,"orderType":"MARKET"}
```
Read portfolio:
```http
GET /api/portfolio
Authorization: Bearer <token>
```
Quotes:
```http
GET /api/market/quotes?symbols=RELIANCE,INFY
```
