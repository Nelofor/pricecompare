CREATE TABLE products (
  id BIGSERIAL PRIMARY KEY,
  canonical_name VARCHAR(250) NOT NULL,
  brand VARCHAR(120),
  model VARCHAR(160),
  category VARCHAR(100),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_products_name ON products (LOWER(canonical_name));

CREATE TABLE price_observations (
  id BIGSERIAL PRIMARY KEY,
  product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
  platform VARCHAR(60) NOT NULL,
  price NUMERIC(12,2) NOT NULL,
  currency VARCHAR(3) NOT NULL DEFAULT 'INR',
  available BOOLEAN NOT NULL DEFAULT TRUE,
  pin_code VARCHAR(10),
  product_url TEXT,
  data_mode VARCHAR(10) NOT NULL CHECK (data_mode IN ('DEMO','LIVE')),
  fetched_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_price_product_time ON price_observations(product_id, fetched_at DESC);
