INSERT INTO customers (customer_number, first_name, last_name, email, phone, state, state_reason, kyc_verified, risk_profile, cash_balance, currency, created_at, updated_at)
VALUES
  ('CUST-1001', 'Alice', 'Morgan', 'alice.morgan@example.com', '+1-555-0101', 'ACTIVE', NULL, TRUE, 'AGGRESSIVE', 12450.0000, 'USD', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('CUST-1002', 'Bob', 'Vance', 'bob.vance@example.com', '+1-555-0102', 'BLOCKED', 'Pending source-of-funds verification', FALSE, 'CONSERVATIVE', 5200.0000, 'USD', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('CUST-1003', 'Clara', 'Chen', 'clara.chen@example.com', '+1-555-0103', 'ACTIVE', NULL, TRUE, 'MODERATE', 3100.5000, 'USD', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO investments (investment_class, customer_number, type, symbol, name, quantity, purchase_price, current_price, purchase_date, exchange, expense_ratio, created_at, updated_at)
VALUES
  ('STOCK', 'CUST-1001', 'STOCK', 'AAPL', 'Apple Inc.', 15.000000, 175.5000, 228.4000, DATE '2025-02-14', 'NASDAQ', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('STOCK', 'CUST-1001', 'STOCK', 'NVDA', 'NVIDIA Corporation', 20.000000, 95.0000, 138.2500, DATE '2025-05-10', 'NASDAQ', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('ETF', 'CUST-1001', 'ETF', 'VOO', 'Vanguard S&P 500 ETF', 10.000000, 440.0000, 512.8000, DATE '2025-01-20', NULL, 0.000300, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('ETF', 'CUST-1002', 'ETF', 'BND', 'Vanguard Total Bond Market ETF', 50.000000, 72.5000, 73.1000, DATE '2025-03-05', NULL, 0.000300, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('STOCK', 'CUST-1003', 'STOCK', 'MSFT', 'Microsoft Corporation', 8.000000, 390.0000, 425.0000, DATE '2025-04-12', 'NASDAQ', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('ETF', 'CUST-1003', 'ETF', 'SCHD', 'Schwab U.S. Dividend Equity ETF', 30.000000, 78.0000, 84.2000, DATE '2025-06-01', NULL, 0.000600, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO orders (order_number, customer_number, order_type, investment_type, symbol, instrument_name, quantity, unit_price, total_amount, status, rejection_reason, created_at)
VALUES
  ('ORD-100001', 'CUST-1001', 'DEPOSIT', NULL, NULL, NULL, NULL, NULL, 20000.0000, 'EXECUTED', NULL, CURRENT_TIMESTAMP),
  ('ORD-100002', 'CUST-1001', 'BUY', 'STOCK', 'AAPL', 'Apple Inc.', 15.000000, 175.5000, 2632.5000, 'EXECUTED', NULL, CURRENT_TIMESTAMP),
  ('ORD-100003', 'CUST-1001', 'BUY', 'ETF', 'VOO', 'Vanguard S&P 500 ETF', 10.000000, 440.0000, 4400.0000, 'EXECUTED', NULL, CURRENT_TIMESTAMP),
  ('ORD-100004', 'CUST-1001', 'DIVIDEND', 'STOCK', 'AAPL', 'Apple Inc.', NULL, NULL, 18.5000, 'EXECUTED', NULL, CURRENT_TIMESTAMP),
  ('ORD-100005', 'CUST-1001', 'BUY', 'STOCK', 'TSLA', 'Tesla Inc.', 100.000000, 250.0000, 25000.0000, 'REJECTED', 'Insufficient cash balance', CURRENT_TIMESTAMP),
  ('ORD-100006', 'CUST-1002', 'DEPOSIT', NULL, NULL, NULL, NULL, NULL, 9000.0000, 'EXECUTED', NULL, CURRENT_TIMESTAMP),
  ('ORD-100007', 'CUST-1002', 'BUY', 'ETF', 'BND', 'Vanguard Total Bond Market ETF', 50.000000, 72.5000, 3625.0000, 'EXECUTED', NULL, CURRENT_TIMESTAMP),
  ('ORD-100008', 'CUST-1002', 'WITHDRAWAL', NULL, NULL, NULL, NULL, NULL, 2500.0000, 'REJECTED', 'Customer account is BLOCKED: Pending source-of-funds verification', CURRENT_TIMESTAMP),
  ('ORD-100009', 'CUST-1003', 'DEPOSIT', NULL, NULL, NULL, NULL, NULL, 10000.0000, 'EXECUTED', NULL, CURRENT_TIMESTAMP),
  ('ORD-100010', 'CUST-1003', 'BUY', 'STOCK', 'MSFT', 'Microsoft Corporation', 8.000000, 390.0000, 3120.0000, 'EXECUTED', NULL, CURRENT_TIMESTAMP),
  ('ORD-100011', 'CUST-1003', 'DIVIDEND', 'ETF', 'SCHD', 'Schwab U.S. Dividend Equity ETF', NULL, NULL, 24.5000, 'EXECUTED', NULL, CURRENT_TIMESTAMP);

INSERT INTO journals (customer_number, type, direction, subject, content, author, date)
VALUES
  ('CUST-1001', 'EMAIL', 'INBOUND', 'TSLA order rejected', 'Hi, I tried to buy 100 shares of TSLA today and the order was rejected. Can you tell me why?', 'alice.morgan@example.com', CURRENT_TIMESTAMP),
  ('CUST-1001', 'EMAIL', 'OUTBOUND', 'Re: TSLA order rejected', 'Hello Alice, your order ORD-100005 for $25,000.00 was rejected because your available cash balance is $12,450.00.', 'support@broker-example.com', CURRENT_TIMESTAMP),
  ('CUST-1002', 'CHAT', 'INBOUND', 'Withdrawal blocked', 'Why was my $2,500 withdrawal rejected? I have $5,200 in my account.', 'bob.vance@example.com', CURRENT_TIMESTAMP),
  ('CUST-1002', 'NOTE', 'INTERNAL', 'Compliance hold', 'Account blocked pending source-of-funds documentation from customer.', 'compliance-team', CURRENT_TIMESTAMP),
  ('CUST-1003', 'EMAIL', 'INBOUND', 'SCHD dividend question', 'When is the next quarterly dividend payout for SCHD?', 'clara.chen@example.com', CURRENT_TIMESTAMP);
