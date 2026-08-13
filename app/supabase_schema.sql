-- ====================================================================
-- İKRA GRAFİK REKLAM - SUPABASE DATABASE SCHEMA & RLS POLICIES
-- ====================================================================
-- Bu SQL dosyasını Supabase Dashboard > SQL Editor alanında çalıştırarak
-- tüm tabloları, RLS politikalarını ve otomatik sipariş kod üretecini kurabilirsiniz.

-- 1. EXTENSIONS
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 2. TABLE: PROFILES (Kullanıcı Profilleri)
CREATE TABLE IF NOT EXISTS public.profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    full_name TEXT NOT NULL,
    phone TEXT,
    email TEXT,
    company_name TEXT,
    address TEXT,
    role TEXT NOT NULL DEFAULT 'CUSTOMER', -- 'CUSTOMER' veya 'ADMIN'
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 3. TABLE: SERVICE CATEGORIES (Hizmet Kategorileri)
CREATE TABLE IF NOT EXISTS public.service_categories (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    description TEXT,
    image_url TEXT,
    icon_name TEXT DEFAULT 'ic_default',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 4. TABLE: SERVICES (Hizmetler & Ürünler)
CREATE TABLE IF NOT EXISTS public.services (
    id TEXT PRIMARY KEY,
    category_id TEXT REFERENCES public.service_categories(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    description TEXT,
    image_url TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 5. TABLE: SERVICE FIELDS (Dinamik Form Alanları)
CREATE TABLE IF NOT EXISTS public.service_fields (
    id TEXT PRIMARY KEY,
    service_id TEXT REFERENCES public.services(id) ON DELETE CASCADE,
    label TEXT NOT NULL,
    field_type TEXT NOT NULL, -- 'TEXT', 'NUMBER', 'SELECT', 'RADIO', 'CHECKBOX', 'DIMENSION_EN_BOY'
    unit TEXT,
    is_required BOOLEAN NOT NULL DEFAULT TRUE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order INT NOT NULL DEFAULT 0,
    help_text TEXT,
    options_json JSONB DEFAULT '[]'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 6. TABLE: SERVICE FIELD OPTIONS (Seçenek Seçenekleri)
CREATE TABLE IF NOT EXISTS public.service_field_options (
    id TEXT PRIMARY KEY,
    field_id TEXT REFERENCES public.service_fields(id) ON DELETE CASCADE,
    option_label TEXT NOT NULL,
    option_value TEXT NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 7. TABLE: ORDERS (Siparişler)
CREATE TABLE IF NOT EXISTS public.orders (
    id TEXT PRIMARY KEY,
    order_code TEXT UNIQUE NOT NULL, -- Format: IKR-2026-0001
    user_id UUID REFERENCES auth.users(id) ON DELETE SET NULL,
    customer_name TEXT NOT NULL,
    customer_phone TEXT NOT NULL,
    customer_email TEXT,
    company_name TEXT,
    address TEXT,
    status TEXT NOT NULL DEFAULT 'RECEIVED', -- RECEIVED, QUOTING, PENDING_APPROVAL, DESIGNING, PRINTING, IN_PRODUCTION, READY, DELIVERED, CANCELLED
    customer_notes TEXT,
    admin_notes TEXT,
    total_price NUMERIC(12,2) DEFAULT 0.00,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 8. TABLE: ORDER ITEMS (Sipariş Kalemleri)
CREATE TABLE IF NOT EXISTS public.order_items (
    id TEXT PRIMARY KEY,
    order_id TEXT REFERENCES public.orders(id) ON DELETE CASCADE,
    service_id TEXT,
    service_name TEXT NOT NULL,
    category_name TEXT,
    quantity INT NOT NULL DEFAULT 1,
    dimensions_text TEXT,
    configurations_json JSONB DEFAULT '{}'::jsonb,
    item_notes TEXT
);

-- 9. TABLE: ORDER FILES (Sipariş Dosyaları)
CREATE TABLE IF NOT EXISTS public.order_files (
    id TEXT PRIMARY KEY,
    order_id TEXT REFERENCES public.orders(id) ON DELETE CASCADE,
    file_name TEXT NOT NULL,
    file_uri TEXT,
    file_type TEXT DEFAULT 'pdf',
    file_size_text TEXT,
    uploaded_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 10. TABLE: ORDER STATUS HISTORY (Sipariş Durum Geçmişi)
CREATE TABLE IF NOT EXISTS public.order_status_history (
    id TEXT PRIMARY KEY,
    order_id TEXT REFERENCES public.orders(id) ON DELETE CASCADE,
    status TEXT NOT NULL,
    note TEXT,
    changed_by TEXT DEFAULT 'Sistem',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ====================================================================
-- AUTOMATIC ORDER CODE GENERATOR (IKR-YYYY-0001 Formatı)
-- ====================================================================

CREATE SEQUENCE IF NOT EXISTS public.order_code_seq START 1;

CREATE OR REPLACE FUNCTION public.generate_order_code()
RETURNS TRIGGER AS $$
DECLARE
    seq_val INT;
    year_val TEXT;
BEGIN
    seq_val := nextval('public.order_code_seq');
    year_val := to_char(CURRENT_DATE, 'YYYY');
    NEW.order_code := 'IKR-' || year_val || '-' || lpad(seq_val::text, 4, '0');
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS set_order_code ON public.orders;
CREATE TRIGGER set_order_code
BEFORE INSERT ON public.orders
FOR EACH ROW
WHEN (NEW.order_code IS NULL OR NEW.order_code = '')
EXECUTE FUNCTION public.generate_order_code();

-- ====================================================================
-- ROW LEVEL SECURITY (RLS) POLICIES
-- ====================================================================

-- Enable RLS on all tables
ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.service_categories ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.services ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.service_fields ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.service_field_options ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.orders ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.order_items ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.order_files ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.order_status_history ENABLE ROW LEVEL SECURITY;

-- 1. PROFILES POLICIES
DROP POLICY IF EXISTS "Users can view own profile or Admin can view all" ON public.profiles;
CREATE POLICY "Users can view own profile or Admin can view all" ON public.profiles
FOR SELECT USING (
    auth.uid() = id OR
    EXISTS (SELECT 1 FROM public.profiles WHERE id = auth.uid() AND role = 'ADMIN')
);

DROP POLICY IF EXISTS "Users can update own profile" ON public.profiles;
CREATE POLICY "Users can update own profile" ON public.profiles
FOR UPDATE USING (auth.uid() = id);

DROP POLICY IF EXISTS "Users can insert own profile" ON public.profiles;
CREATE POLICY "Users can insert own profile" ON public.profiles
FOR INSERT WITH CHECK (auth.uid() = id);

-- 2. PUBLIC CATALOG READ POLICIES (Categories & Services)
DROP POLICY IF EXISTS "Public read service categories" ON public.service_categories;
CREATE POLICY "Public read service categories" ON public.service_categories FOR SELECT USING (true);

DROP POLICY IF EXISTS "Public read services" ON public.services;
CREATE POLICY "Public read services" ON public.services FOR SELECT USING (true);

DROP POLICY IF EXISTS "Public read service fields" ON public.service_fields;
CREATE POLICY "Public read service fields" ON public.service_fields FOR SELECT USING (true);

DROP POLICY IF EXISTS "Public read service field options" ON public.service_field_options;
CREATE POLICY "Public read service field options" ON public.service_field_options FOR SELECT USING (true);

-- Admin Catalog Write Policies
DROP POLICY IF EXISTS "Admin manage categories" ON public.service_categories;
CREATE POLICY "Admin manage categories" ON public.service_categories FOR ALL USING (
    EXISTS (SELECT 1 FROM public.profiles WHERE id = auth.uid() AND role = 'ADMIN')
);

DROP POLICY IF EXISTS "Admin manage services" ON public.services;
CREATE POLICY "Admin manage services" ON public.services FOR ALL USING (
    EXISTS (SELECT 1 FROM public.profiles WHERE id = auth.uid() AND role = 'ADMIN')
);

-- 3. ORDERS POLICIES
-- Customers can insert orders
DROP POLICY IF EXISTS "Anyone can insert order" ON public.orders;
CREATE POLICY "Anyone can insert order" ON public.orders FOR INSERT WITH CHECK (true);

-- Customers can view their own orders or Admin can view all orders
DROP POLICY IF EXISTS "Customers view own orders or Admin view all" ON public.orders;
CREATE POLICY "Customers view own orders or Admin view all" ON public.orders
FOR SELECT USING (
    auth.uid() = user_id OR
    user_id IS NULL OR
    EXISTS (SELECT 1 FROM public.profiles WHERE id = auth.uid() AND role = 'ADMIN')
);

-- Admin can update orders
DROP POLICY IF EXISTS "Admin update orders" ON public.orders;
CREATE POLICY "Admin update orders" ON public.orders FOR UPDATE USING (
    EXISTS (SELECT 1 FROM public.profiles WHERE id = auth.uid() AND role = 'ADMIN')
);

-- 4. ORDER ITEMS, FILES & HISTORY POLICIES
DROP POLICY IF EXISTS "Insert order items" ON public.order_items;
CREATE POLICY "Insert order items" ON public.order_items FOR INSERT WITH CHECK (true);

DROP POLICY IF EXISTS "Read order items" ON public.order_items;
CREATE POLICY "Read order items" ON public.order_items FOR SELECT USING (true);

DROP POLICY IF EXISTS "Insert order files" ON public.order_files;
CREATE POLICY "Insert order files" ON public.order_files FOR INSERT WITH CHECK (true);

DROP POLICY IF EXISTS "Read order files" ON public.order_files;
CREATE POLICY "Read order files" ON public.order_files FOR SELECT USING (true);

DROP POLICY IF EXISTS "Insert order status history" ON public.order_status_history;
CREATE POLICY "Insert order status history" ON public.order_status_history FOR INSERT WITH CHECK (true);

DROP POLICY IF EXISTS "Read order status history" ON public.order_status_history;
CREATE POLICY "Read order status history" ON public.order_status_history FOR SELECT USING (true);
