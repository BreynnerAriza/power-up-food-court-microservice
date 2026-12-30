INSERT INTO categories (name, description) VALUES
    ('Entradas', 'Platos ligeros para comenzar la comida'),
    ('Platos fuertes', 'Platos principales del menu'),
    ('Bebidas', 'Bebidas frias y calientes'),
    ('Postres', 'Opciones dulces para finalizar la comida')
ON CONFLICT (name) DO NOTHING;
