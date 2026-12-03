create table orders (
  id         bigint auto_increment primary key,
  user_id    varchar(100)  not null,
  status     varchar(20)   not null,
  total      decimal(12,2) not null,
  created_at timestamp(6)  not null,
  index idx_orders_user (user_id)
);

create table order_lines (
  order_id   bigint        not null,
  product_id bigint        not null,
  name       varchar(120)  not null,
  unit_price decimal(12,2) not null,
  qty        int           not null,
  constraint fk_lines_order foreign key (order_id) references orders (id)
);
