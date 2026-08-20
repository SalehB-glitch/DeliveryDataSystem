# HW4 fixes

Implemented fixes for the reported issues:

- Rider, restaurant-admin, customer and system-admin login flows are connected to the shared database.
- RestAdminDashboard.fxml now uses the correct controller and all referenced actions exist.
- Customer orders are inserted through DeliveryDataBase.addOrder(), not into a copied getter list.
- Customer UI includes withdrawal, email update, restaurant search/filtering, previously ordered restaurants and premium-restaurant view.
- System-admin order creation was removed from the JavaFX management screen; the screen is now view/filter/report oriented.
- Restaurant management supports Regular/Fast Food/Premium creation and cuisine filtering.
- Restaurant-admin management supports search and restaurant assignment.
- Customer management already had search/withdraw/show-orders; validation was strengthened.
- Order sorting now includes the required ordered-date Lambda sort and is connected to JavaFX.
- SystemReports.getMax() correctly returns the highest-balance Customer.
- Loading restores customer codes, restaurant subtype data/codes, riders, restaurant admins, managed-restaurant relationships, orders and rider/order relationships.
- Saving persists restaurant subtype fields, rider availability/assignments, restaurant-admin managed restaurants, customers and orders.
- Save/load success messages are shown only when the operation actually succeeds.
- Negative prices/fees, invalid ratings, invalid dates, negative balances and blank required fields are rejected.
- Model-layer sources compile successfully with Java 21.

Login test credentials in the supplied sample data:
- System admin: admin / 12345
- Restaurant admin: saraRest / 12345
- Rider: Ri0001 / 0529876543
- Customer: C0001 / 0501234567 (phone is optional for customer login, but supported)
