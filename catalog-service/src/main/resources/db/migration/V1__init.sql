create table product (
  id          bigint auto_increment primary key,
  sku         varchar(40)  not null unique,
  name        varchar(120) not null,
  description varchar(500),
  price       decimal(12,2) not null,
  stock       int not null
);

insert into product (sku, name, description, price, stock) values
  ('LAP-001', 'Laptop 14"',         'Lightweight 14 inch laptop',      1299.00, 25),
  ('PHN-001', 'Smartphone',         '6.1 inch smartphone, 128 GB',      799.00, 60),
  ('HDP-001', 'Headphones',         'Noise cancelling headphones',      249.00, 100),
  ('KBD-001', 'Mechanical keyboard','Hot-swappable switches',           129.00, 40),
  ('MON-001', '27" monitor',        '4K IPS monitor',                   449.00, 15);
