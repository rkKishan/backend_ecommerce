INSERT INTO categories (name, slug) VALUES
    ('Electronics', 'electronics'),
    ('Fitness', 'fitness'),
    ('Apparel', 'apparel'),
    ('Home & Kitchen', 'home-kitchen'),
    ('Books', 'books')
ON CONFLICT (slug) DO NOTHING;
