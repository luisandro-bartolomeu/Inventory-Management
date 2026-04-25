insert into categories (name, description)
values
    ('Electronics', 'Electronic inventory'),
    ('Office', 'Office supplies')
on conflict (name) do nothing;

insert into suppliers (name, contact_email, contact_phone)
values
    ('Default Supplier', 'supplier@example.com', '+212600000000')
on conflict (name) do nothing;
