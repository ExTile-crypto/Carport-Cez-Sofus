BEGIN;

CREATE TABLE IF NOT EXISTS public.users
(
    user_id  uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    email    varchar NOT NULL UNIQUE,
    password varchar NOT NULL,
    role     varchar NOT NULL CHECK (role IN ('customer', 'salesperson')),
    name     varchar NOT NULL,
    address  varchar,
    zip      integer,
    phone    varchar
    );

INSERT INTO public.users (email, password, role, name)
VALUES ('seller@fog.dk', 'demo1234', 'salesperson', 'Demo Sælger')
    ON CONFLICT (email) DO NOTHING;

CREATE TABLE IF NOT EXISTS public.orders
(
    order_id       uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id    uuid NOT NULL REFERENCES public.users (user_id),
    salesperson_id uuid REFERENCES public.users (user_id),
    width          integer NOT NULL,
    length         integer NOT NULL,
    status         varchar NOT NULL DEFAULT 'request'
    CHECK (status IN ('request', 'offer_sent', 'paid', 'delivered')),
    sales_price    numeric(10,2),
    creation_date  timestamp NOT NULL DEFAULT now()
    );

UPDATE public.orders SET status = 'payment_confirmed' WHERE status = 'paid';

ALTER TABLE public.orders DROP CONSTRAINT IF EXISTS orders_status_check;
ALTER TABLE public.orders ADD CONSTRAINT orders_status_check
    CHECK (status IN ('request', 'offer_sent', 'payment_sent', 'payment_confirmed', 'delivered'));

CREATE TABLE IF NOT EXISTS public.materials
(
    material_id  uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name         varchar NOT NULL,
    type         varchar NOT NULL,
    unit         varchar NOT NULL,
    length       integer,
    thickness_mm integer,
    width_mm     integer,
    price        numeric(10,2) NOT NULL
    );

CREATE TABLE IF NOT EXISTS public.order_lines
(
    order_line_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id      uuid NOT NULL REFERENCES public.orders (order_id) ON DELETE CASCADE,
    material_id   uuid NOT NULL REFERENCES public.materials (material_id),
    quantity      integer NOT NULL,
    description   varchar NOT NULL
    );

-- Seed the materials, but only when the table is empty.
INSERT INTO public.materials (name, type, unit, length, thickness_mm, width_mm, price)
SELECT v.name, v.type, v.unit, v.length, v.thickness_mm, v.width_mm, v.price
FROM (VALUES
          -- Stern
          ('25x200 mm trykimp. brædt',          'UNDERSTERN',       'stk',   360,  25,  200,  60.00),
          ('25x200 mm trykimp. brædt',          'UNDERSTERN',       'stk',   540,  25,  200,  90.00),
          ('25x125 mm trykimp. brædt',          'OVERSTERN',        'stk',   360,  25,  125,  40.00),
          ('25x125 mm trykimp. brædt',          'OVERSTERN',        'stk',   540,  25,  125,  60.00),
          -- Shed frame and door
          ('38x73 mm lægte ubehandlet',         'LAEGTE',           'stk',   420,  38,   73,  30.00),
          ('45x95 mm reglar ubehandlet',        'REGLAR',           'stk',   270,  45,   95,  35.00),
          ('45x95 mm reglar ubehandlet',        'REGLAR',           'stk',   240,  45,   95,  30.00),
          -- Remme and spær
          ('45x195 mm spærtræ ubehandlet',      'SPAERTRAE',        'stk',   600,  45,  195, 100.00),
          ('45x195 mm spærtræ ubehandlet',      'SPAERTRAE',        'stk',   480,  45,  195,  80.00),
          -- Stolper
          ('97x97 mm trykimp. stolpe',          'STOLPE',           'stk',   300,  97,   97,  75.00),
          -- Cladding and vandbrædt
          ('19x100 mm trykimp. brædt',          'BRAEDT',           'stk',   210,  19,  100,  10.00),
          ('19x100 mm trykimp. brædt',          'VANDBRAEDT',           'stk',   540,  19,  100,  25.00),
          ('19x100 mm trykimp. brædt',          'VANDBRAEDT',           'stk',   360,  19,  100,  17.00),
          -- Roof
          ('Plastmo Ecolite blåtonet tagplade', 'TAGPLADE',         'stk',   600, NULL, NULL,  95.00),
          ('Plastmo Ecolite blåtonet tagplade', 'TAGPLADE',         'stk',   360, NULL, NULL,  57.00),
          -- Screws, brackets and fittings
          ('Plastmo bundskruer 200 stk.',       'BUNDSKRUE',        'pakke', NULL, NULL, NULL,  70.00),
          ('Hulbånd 1x20 mm 10 m',              'HULBAAND',         'rulle', NULL, NULL, NULL,  65.00),
          ('Universalbeslag 190 mm højre',      'BESLAG_HOEJRE',    'stk',   NULL, NULL, NULL,  20.00),
          ('Universalbeslag 190 mm venstre',    'BESLAG_VENSTRE',   'stk',   NULL, NULL, NULL,  20.00),
          ('4,5x60 mm skruer 200 stk.',         'SKRUE_STERN',      'pakke', NULL, NULL, NULL,  45.00),
          ('4,0x50 mm beslagskruer 250 stk.',   'BESLAGSKRUE',      'pakke', NULL, NULL, NULL,  50.00),
          ('Bræddebolt 10x120 mm',              'BRAEDDEBOLT',      'stk',   NULL, NULL, NULL,  12.00),
          ('Firkantskive 40x40x11 mm',          'FIRKANTSKIVE',     'stk',   NULL, NULL, NULL,  10.00),
          ('4,5x70 mm skruer 400 stk.',         'SKRUE_BEKL_YDER',  'pakke', NULL, NULL, NULL,  70.00),
          ('4,5x50 mm skruer 300 stk.',         'SKRUE_BEKL_INDER', 'pakke', NULL, NULL, NULL,  55.00),
          ('Stalddørsgreb 50x75',               'DOERGREB',         'sæt',   NULL, NULL, NULL,  65.00),
          ('T-hængsel 390 mm',                  'HAENGSEL',         'stk',   NULL, NULL, NULL,  40.00),
          ('Vinkelbeslag 35',                   'VINKELBESLAG',     'stk',   NULL, NULL, NULL,  10.00)
     ) AS v(name, type, unit, length, thickness_mm, width_mm, price)
WHERE NOT EXISTS (SELECT 1 FROM public.materials);

END;