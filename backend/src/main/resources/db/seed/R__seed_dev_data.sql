-- Du lieu mau cho moi truong dev. KHONG dung cho production.
-- Chay sau tat ca migration trong db/migration va chi nap khi database con trong (bang users chua co dong nao).
-- Mat khau cua moi tai khoan mau: Abcd1234!
-- Ngay chay cua cac chuyen xe duoc tinh theo ngay nap du lieu (tu 6 ngay truoc den 14 ngay sau).
DO $seed$
BEGIN
IF EXISTS (SELECT 1 FROM users) THEN
    RAISE NOTICE 'Database da co du lieu, bo qua seed';
    RETURN;
END IF;

INSERT INTO roles(role_id,role_name,description,created_at,updated_at,version,uuid,is_deleted) VALUES
(1,'ADMIN','Full system administration rights',now(),now(),0,gen_random_uuid(),false),
(2,'CLIENT','User accessing and using services',now(),now(),0,gen_random_uuid(),false),
(3,'OPERATOR','Operator accessing and using services',now(),now(),0,gen_random_uuid(),false),
(4,'DRIVER','Driver receiving and completing trips',now(),now(),0,gen_random_uuid(),false);
PERFORM setval('role_sequence',4);

INSERT INTO users(user_id,user_name,email,phone_number,password_hash,full_name,avatar_url,is_email_verified,is_phone_verified,is_active,created_at,updated_at,version,uuid,is_deleted) VALUES
(1,'Admin','vexeviet@gmail.com','0123456789','$2a$10$eFmhIh5ppxavZnXm8Uki/uW5UDc57RjfVgxw7IF6qTmSgmNnXL7e.','Admin vexeviet','default.png',true,true,true,now(),now(),0,gen_random_uuid(),false);
INSERT INTO user_roles(user_roles_id,assigned_at,user_id,assigned_by,role_id)
SELECT nextval('user_role_sequence'),now(),1,1,role_id FROM roles ORDER BY role_id;

INSERT INTO users(user_id,user_name,email,phone_number,password_hash,full_name,avatar_url,is_email_verified,is_phone_verified,is_active,created_at,updated_at,version,uuid,is_deleted)
SELECT v.id,v.un,v.un||'@example.com',v.ph,'$2a$10$eFmhIh5ppxavZnXm8Uki/uW5UDc57RjfVgxw7IF6qTmSgmNnXL7e.',v.fn,'default.png',true,true,true,now()-v.d*interval '1 day',now(),0,gen_random_uuid(),false
FROM (VALUES (2,'tranthib','0912345678','Tran Thi B',60),(3,'levanc','0922334455','Le Van C',55),(4,'phaminhd','0933445566','Pham Minh D',50),(5,'hoanggiae','0944556677','Hoang Gia E',45),
(6,'nguyenthilan','0388112233','Nguyen Thi Lan',40),(7,'lehoanglong','0377334455','Le Hoang Long',35),(8,'phambaongoc','0366445566','Pham Bao Ngoc',30),(9,'staff_admin','0999888777','Admin Root',100),(10,'taixe01','0999888111','Nguyen Van Tai',50)) v(id,un,ph,fn,d);
PERFORM setval('user_sequence',10);
INSERT INTO user_roles(user_roles_id,assigned_at,user_id,assigned_by,role_id)
SELECT nextval('user_role_sequence'),now(),v.u,1,r.role_id FROM (VALUES (2,'OPERATOR'),(3,'OPERATOR'),(4,'OPERATOR'),(5,'OPERATOR'),(2,'CLIENT'),(3,'CLIENT'),(4,'CLIENT'),(5,'CLIENT'),(6,'CLIENT'),(7,'CLIENT'),(8,'CLIENT'),(9,'ADMIN'),(10,'DRIVER')) v(u,r) JOIN roles r ON r.role_name=v.r;

INSERT INTO operators(operators_id,name,slug,address,city,state,country,phone,email,logo_url,description,rating,total_reviews,total_trips,verification_status,is_active,user_id,created_at,updated_at,version,uuid,is_deleted) VALUES
(1,'Ve Xe Viet Express','ve-xe-viet-express','1 Nguyen Hue','Ho Chi Minh','Ho Chi Minh','Vietnam','012345678','vexeviet@gmail.com','default.png','Nha xe mau cua he thong',4.6,0,0,'APPROVED',true,1,now(),now(),0,gen_random_uuid(),false);
INSERT INTO operators(operators_id,name,slug,business_license,tax_code,address,city,state,country,postal_code,phone,email,logo_url,description,rating,total_reviews,total_trips,verification_status,is_active,user_id,created_at,updated_at,version,uuid,is_deleted) VALUES
(2,'Xe ABC','xe-abc','BL123','TAX001','123 Đường A','Hà Nội','Hà Nội','Vietnam','100000','0123456789','abc@example.com','default.png','Nhà xe uy tín tại Hà Nội',4.5,0,0,'APPROVED',true,2,now(),now(),0,gen_random_uuid(),false),
(3,'Xe DEF','xe-def','BL124','TAX002','456 Đường B','Hồ Chí Minh','HCM','Vietnam','700000','0987654321','def@example.com','default.png','Nhà xe chất lượng cao',4.2,0,0,'APPROVED',true,3,now(),now(),0,gen_random_uuid(),false),
(4,'Xe GHI','xe-ghi','BL125','TAX003','789 Đường C','Đà Nẵng','Đà Nẵng','Vietnam','550000','0912345678','ghi@example.com','default.png','Nhà xe đang chờ duyệt',null,0,0,'PENDING',false,4,now(),now(),0,gen_random_uuid(),false),
(5,'Xe JKL','xe-jkl','BL126','TAX004','321 Đường D','Cần Thơ','Cần Thơ','Vietnam','900000','0923456789','jkl@example.com','default.png','Nhà xe phục vụ đường dài',4.0,0,0,'APPROVED',true,5,now(),now(),0,gen_random_uuid(),false);
PERFORM setval('operators_seq',5);
INSERT INTO operator_settings(operator_settings_id,cancellation_hours_before,refund_percentage,booking_buffer_minutes,commission_percentage,is_auto_confirm_booking,is_allow_seat_selection,operators_id,created_at,updated_at,version,uuid,is_deleted)
SELECT nextval('operator_settings_sequence'),24,50,15,10,true,true,operators_id,now(),now(),0,gen_random_uuid(),false FROM operators;
 INSERT INTO routes (
     routes_id,name,from_province,from_city,to_province,
     to_city,distance_km,estimated_duration_minutes,is_popular,is_active,
     created_at, updated_at,version, uuid, is_deleted
 ) VALUES
       (1,'Ha Noi - Ho Chi Minh','Ha Noi','Ba Dinh','Ho Chi Minh','District 1',
        1720.50,1800,TRUE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (2,'Da Nang - Ha Noi','Da Nang','Hai Chau','Ha Noi','Cau Giay',
        765.30,900,TRUE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (3,'Ho Chi Minh - Can Tho','Ho Chi Minh','District 5','Can Tho','Ninh Kieu',
        170.80,240,FALSE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (4,'Ha Noi - Hai Phong','Ha Noi','Long Bien','Hai Phong','Hong Bang',
        120.50,150,TRUE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (5,'Ho Chi Minh - Vung Tau','Ho Chi Minh','District 7','Ba Ria - Vung Tau','Vung Tau',
        95.80,120,TRUE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (6,'Can Tho - Ca Mau','Can Tho','Ninh Kieu','Ca Mau','Ca Mau City',
        180.30,240,FALSE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (7,'Hue - Da Nang','Thua Thien Hue','Hue City','Da Nang','Lien Chieu',
        102.40,150,TRUE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (8,'Nha Trang - Da Lat','Khanh Hoa','Nha Trang','Lam Dong','Da Lat',
        134.70,210,TRUE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (9,'Ha Noi - Lao Cai','Ha Noi','Nam Tu Liem','Lao Cai','Lao Cai City',
        296.40,360,TRUE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (10,'Ha Noi - Quang Ninh','Ha Noi','Dong Da','Quang Ninh','Ha Long',
        155.20,210,TRUE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (11,'Ho Chi Minh - Da Lat','Ho Chi Minh','Thu Duc','Lam Dong','Da Lat',
        308.90,420,TRUE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (12,'Ho Chi Minh - Phan Thiet','Ho Chi Minh','Binh Thanh','Binh Thuan','Phan Thiet',
        198.60,300,TRUE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (13,'Da Nang - Quy Nhon','Da Nang','Thanh Khe','Binh Dinh','Quy Nhon',
        322.70,420,TRUE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (14,'Da Nang - Quang Ngai','Da Nang','Son Tra','Quang Ngai','Quang Ngai City',
        132.40,180,FALSE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (15,'Can Tho - Rach Gia','Can Tho','Cai Rang','Kien Giang','Rach Gia',
        115.30,150,FALSE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (16,'Can Tho - Soc Trang','Can Tho','Ninh Kieu','Soc Trang','Soc Trang City',
        62.80,90,FALSE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (17,'Hue - Quang Tri','Thua Thien Hue','Huong Thuy','Quang Tri','Dong Ha',
        75.60,100,FALSE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (18,'Nha Trang - Phan Rang','Khanh Hoa','Nha Trang','Ninh Thuan','Phan Rang',
        105.40,150,FALSE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (19,'Buon Ma Thuot - Pleiku','Dak Lak','Buon Ma Thuot','Gia Lai','Pleiku',
        181.90,240,FALSE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE),
       (20,'Vinh - Ha Tinh','Nghe An','Vinh City','Ha Tinh','Ha Tinh City',
        54.70,75,FALSE,TRUE,NOW(),NOW(),0,gen_random_uuid(),FALSE);
PERFORM setval('routes_sequence', (SELECT MAX(routes_id) FROM routes), true);
INSERT INTO seat_layout_templates (
    seat_layout_templates_id,
    code,
    name,
    total_seats,
    floor_count
) VALUES
      (nextval('seat_layout_templates_seq'), 'LAYOUT_45_2F', 'Xe 45 chỗ - 2 tầng', 45, 2),
      (nextval('seat_layout_templates_seq'), 'LAYOUT_34_SLEEP', 'Xe giường nằm 34 chỗ', 34, 2),
      (nextval('seat_layout_templates_seq'), 'LAYOUT_28_SLEEP', 'Xe giường nằm 28 chỗ', 28, 2),
      (nextval('seat_layout_templates_seq'), 'LAYOUT_35_1F', 'Xe 35 chỗ - 1 tầng', 35, 1);
INSERT INTO seats_templates (
    seats_templates_id,
    seat_number,
    seat_type,
    floor_number,
    row_number,
    column_number,
    price_multiplier,
    is_available,
    seat_layout_templates_id
)
SELECT
    nextval('seats_templates_seq'),

    CASE
        WHEN gs <= 22 THEN 'A' || LPAD(gs::text, 2, '0')
        ELSE 'B' || LPAD((gs - 22)::text, 2, '0')
        END AS seat_number,

    CASE
        WHEN gs IN (1,2,3,4,23,24,25,26) THEN 'VIP'
        ELSE 'NORMAL'
        END AS seat_type,

    CASE
        WHEN gs <= 22 THEN 1 ELSE 2
        END AS floor_number,

    CASE
        WHEN gs <= 22 THEN ((gs - 1) / 4) + 1
        ELSE ((gs - 23) / 4) + 1
        END AS row_number,

    CASE
        WHEN gs <= 22 THEN ((gs - 1) % 4) + 1
        ELSE ((gs - 23) % 4) + 1
END AS column_number,

    CASE
        WHEN gs IN (1,2,3,4,23,24,25,26) THEN 1.3::numeric
        ELSE 1.0::numeric
END AS price_multiplier,

    TRUE,
    1
FROM generate_series(1, 45) gs;


INSERT INTO seats_templates (
    seats_templates_id,
    seat_number,
    seat_type,
    floor_number,
    row_number,
    column_number,
    price_multiplier,
    is_available,
    seat_layout_templates_id
)
SELECT
    nextval('seats_templates_seq'),

    CASE
        WHEN gs <= 17 THEN 'C' || LPAD(gs::text, 2, '0')
        ELSE 'D' || LPAD((gs - 17)::text, 2, '0')
        END,

    'SLEEP',

    CASE
        WHEN gs <= 17 THEN 1 ELSE 2
        END,

    ((gs - 1) % 17) + 1,
    1,

    2.0::numeric,
    TRUE,
    2
FROM generate_series(1, 34) gs;

INSERT INTO seats_templates (
    seats_templates_id,
    seat_number,
    seat_type,
    floor_number,
    row_number,
    column_number,
    price_multiplier,
    is_available,
    seat_layout_templates_id
)
SELECT
    nextval('seats_templates_seq'),

    CASE
        WHEN gs <= 14 THEN 'C' || LPAD(gs::text, 2, '0')
        ELSE 'D' || LPAD((gs - 14)::text, 2, '0')
        END,

    'SLEEP',

    CASE
        WHEN gs <= 14 THEN 1 ELSE 2
        END,

    ((gs - 1) % 14) + 1,
    1,

    2.0::numeric,
    TRUE,
    3
FROM generate_series(1, 28) gs;

INSERT INTO seats_templates (
    seats_templates_id,
    seat_number,
    seat_type,
    floor_number,
    row_number,
    column_number,
    price_multiplier,
    is_available,
    seat_layout_templates_id
)
SELECT
    nextval('seats_templates_seq'),

    'A' || LPAD(gs::text, 2, '0')            AS seat_number,

    'NORMAL'                                AS seat_type,

    1                                       AS floor_number,

    ((gs - 1) / 5) + 1                      AS row_number,

    ((gs - 1) % 5) + 1                      AS column_number,

    1.0::numeric                            AS price_multiplier,

    TRUE                                    AS is_available,

    4                                       AS seat_layout_templates_id
FROM generate_series(1, 35) gs;
INSERT INTO pickup_points(pickup_points_id,location_name,address,display_order,is_active,routes_id,created_at,updated_at,version,uuid,is_deleted)
SELECT nextval('pickup_points_sequence'),k.p||r.from_city,r.from_city||', '||r.from_province,k.o,true,r.routes_id,now(),now(),0,gen_random_uuid(),false FROM routes r,(VALUES('Ben xe ',1),('Van phong ',2)) k(p,o) ORDER BY r.routes_id,k.o;
INSERT INTO dropoff_points(dropoff_points_id,location_name,address,display_order,is_active,routes_id,created_at,updated_at,version,uuid,is_deleted)
SELECT nextval('dropoff_points_sequence'),k.p||r.to_city,r.to_city||', '||r.to_province,k.o,true,r.routes_id,now(),now(),0,gen_random_uuid(),false FROM routes r,(VALUES('Ben xe ',1),('Van phong ',2)) k(p,o) ORDER BY r.routes_id,k.o;

-- one vehicle per route (vehicle id = route id)
INSERT INTO vehicles(vehicles_id,plate_number,vehicle_type,brand,model,manufacture_year,total_seats,floor_count,amenities,active,operators_id,created_at,updated_at,version,uuid,is_deleted)
SELECT r.routes_id,'30A-'||(10000+r.routes_id),CASE l.seat_layout_templates_id WHEN 3 THEN 'Limousine' ELSE 'Bus' END,(ARRAY['Hyundai','Thaco','Mercedes','Toyota'])[l.seat_layout_templates_id],(ARRAY['Universe','Mobihome','Sprinter','Coaster'])[l.seat_layout_templates_id],2019+r.routes_id%5,l.total_seats,l.floor_count,'{"wifi":true,"ac":true}',true,(ARRAY[1,2,3,5])[1+(r.routes_id-1)/5],now(),now(),0,gen_random_uuid(),false
FROM routes r JOIN seat_layout_templates l ON l.seat_layout_templates_id=1+(r.routes_id-1)%4;
PERFORM setval('vehicles_seq',20);
INSERT INTO seats(seats_id,seat_number,seat_type,floor_number,row_number,column_number,price_multiplier,is_available,vehicles_id,created_at,updated_at,version,uuid,is_deleted)
SELECT nextval('seats_sequence'),t.seat_number,t.seat_type,t.floor_number,t.row_number,t.column_number,t.price_multiplier,true,v.vehicles_id,now(),now(),0,gen_random_uuid(),false FROM vehicles v JOIN seats_templates t ON t.seat_layout_templates_id=1+(v.vehicles_id-1)%4 ORDER BY v.vehicles_id,t.seats_templates_id;

INSERT INTO trips(trips_id,trip_code,departure_time,arrival_time,base_price,total_seats,available_seats,status,published,operators_id,routes_id,vehicles_id,created_at,updated_at,version,uuid,is_deleted)
SELECT nextval('trips_seq'),'TRIP-'||r.routes_id||'-'||to_char(x.dep AT TIME ZONE 'Asia/Ho_Chi_Minh','YYYYMMDD'),x.dep,x.dep+r.estimated_duration_minutes*interval '1 minute',greatest(60000,round(r.distance_km*450/10000)*10000),v.total_seats,v.total_seats,CASE WHEN d<0 THEN 'COMPLETED' ELSE 'SCHEDULED' END,true,v.operators_id,r.routes_id,v.vehicles_id,now()-interval '10 days',now(),0,gen_random_uuid(),false
FROM generate_series(-6,14) d CROSS JOIN routes r JOIN vehicles v ON v.vehicles_id=r.routes_id
CROSS JOIN LATERAL (SELECT ((now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date+d+(6+r.routes_id%5*3)*interval '1 hour') AT TIME ZONE 'Asia/Ho_Chi_Minh' dep) x
WHERE d<>0 AND (r.estimated_duration_minutes<=600 OR d%2=0) ORDER BY d,r.routes_id;
INSERT INTO seat_instances(seat_instances_id,seat_number,status,price,trips_id,seats_id,created_at,updated_at,version,uuid,is_deleted)
SELECT nextval('seat_instances_sequence'),s.seat_number,'AVAILABLE',t.base_price*s.price_multiplier,t.trips_id,s.seats_id,now(),now(),0,gen_random_uuid(),false FROM trips t JOIN seats s USING(vehicles_id) ORDER BY t.trips_id,s.seats_id;

-- two bookings (two seats each) on trips from day -6 to +4 of routes 1..12; every 9th is cancelled and holds no seat
CREATE TEMP TABLE b ON COMMIT DROP AS
SELECT nextval('bookings_sequence') id,x.*,(6+(rn%3))::bigint uid,rn%9=0 cancelled,CASE WHEN x.status='COMPLETED' THEN x.departure_time-interval '2 days' ELSE now()-(1+rn%20)*interval '1 hour' END at
FROM (SELECT t.*,n,row_number() OVER (ORDER BY t.departure_time,t.trips_id,n) rn FROM trips t,generate_series(0,1) n WHERE t.routes_id<=12 AND t.departure_time<now()+interval '4 days') x;
CREATE TEMP TABLE bs ON COMMIT DROP AS
SELECT b.id,si.seat_instances_id sid,si.seat_number,si.price FROM b JOIN (SELECT *,row_number() OVER (PARTITION BY trips_id ORDER BY seat_instances_id) k FROM seat_instances) si ON si.trips_id=b.trips_id AND si.k IN (2*b.n+1,2*b.n+2);
INSERT INTO bookings(bookings_id,booking_code,status,payment_status,passenger_name,passenger_phone,passenger_email,seat_numbers,total_seats,subtotal,discount_amount,total_price,reserved_at,confirmed_at,cancelled_at,expires_at,trips_id,user_id,pickup_points_id,dropoff_points_id,created_at,updated_at,version,uuid,is_deleted)
SELECT b.id,'BKG-'||upper(substr(gen_random_uuid()::text,1,8)),CASE WHEN cancelled THEN 'CANCELLED' WHEN b.status='COMPLETED' THEN 'COMPLETED' ELSE 'CONFIRMED' END,CASE WHEN cancelled THEN 'UNPAID' ELSE 'PAID' END,u.full_name,u.phone_number,u.email,a.nums,a.c,a.p,0,a.p,at,CASE WHEN NOT cancelled THEN at+interval '5 minutes' END,CASE WHEN cancelled THEN at+interval '15 minutes' END,at+interval '15 minutes',b.trips_id,uid,
(SELECT min(pickup_points_id) FROM pickup_points p WHERE p.routes_id=b.routes_id),(SELECT min(dropoff_points_id) FROM dropoff_points p WHERE p.routes_id=b.routes_id),at,at,0,gen_random_uuid(),false
FROM b JOIN users u ON u.user_id=uid JOIN (SELECT id,jsonb_agg(seat_number ORDER BY sid) nums,count(*) c,sum(price) p FROM bs GROUP BY id) a ON a.id=b.id;
UPDATE seat_instances si SET status='BOOKED',bookings_id=b.id,user_id=b.uid FROM bs JOIN b USING(id) WHERE si.seat_instances_id=bs.sid AND NOT b.cancelled;
UPDATE trips t SET available_seats=(SELECT count(*) FROM seat_instances s WHERE s.trips_id=t.trips_id AND s.status='AVAILABLE');
INSERT INTO payments(payments_id,amount,payment_method,status,transaction_id,paid_at,bookings_id,created_at,updated_at,version,uuid,is_deleted)
SELECT nextval('payments_sequence'),total_price,CASE WHEN bookings_id%4=0 THEN 'PAYPAL' ELSE 'VN_PAY' END,'SUCCESS','SEED-'||bookings_id,confirmed_at,bookings_id,created_at,confirmed_at,0,gen_random_uuid(),false FROM bookings WHERE payment_status='PAID';
INSERT INTO tickets(tickets_id,ticket_code,seat_number,qr_code_data,passenger_name,passenger_phone,is_used,issued_at,used_at,bookings_id,created_at,updated_at,version,uuid,is_deleted)
SELECT nextval('tickets_sequence'),c.code,c.seat_number,format('ticketCode=%s|bookingId=%s|seat=%s|route=%s|departure=%s',c.code,k.bookings_id,c.seat_number,r.name,t.departure_time),k.passenger_name,k.passenger_phone,k.status='COMPLETED',k.confirmed_at,CASE WHEN k.status='COMPLETED' THEN t.departure_time END,k.bookings_id,k.confirmed_at,k.confirmed_at,0,gen_random_uuid(),false
FROM (SELECT *,gen_random_uuid()::text code FROM bs) c JOIN bookings k ON k.bookings_id=c.id JOIN trips t USING(trips_id) JOIN routes r USING(routes_id) WHERE k.payment_status='PAID';
INSERT INTO reviews(reviews_id,comment,helpful_count,images,rating_driver,rating_overall,rating_service,rating_vehicle,verified_purchase,visible,bookings_id,operators_id,trips_id,user_id,created_at,updated_at,version,uuid,is_deleted)
SELECT nextval('reviews_sequence'),(ARRAY['Xe sạch sẽ, đúng giờ','Tài xế thân thiện, chạy êm','Dịch vụ ổn, sẽ đi lại'])[1+k.bookings_id%3],0,'[]',5,4+(k.bookings_id%2)::int,4,5,true,true,k.bookings_id,t.operators_id,t.trips_id,k.user_id,t.arrival_time,t.arrival_time,0,gen_random_uuid(),false FROM bookings k JOIN trips t USING(trips_id) WHERE k.status='COMPLETED' AND k.bookings_id%2=0 AND t.arrival_time<now();
UPDATE operators o SET total_trips=(SELECT count(*) FROM trips t WHERE t.operators_id=o.operators_id AND status='COMPLETED'),total_reviews=(SELECT count(*) FROM reviews r WHERE r.operators_id=o.operators_id),rating=coalesce((SELECT round(avg(rating_overall),1) FROM reviews r WHERE r.operators_id=o.operators_id),rating);
INSERT INTO promotions(promotions_id,code,description,discount_type,discount_value,max_discount_amount,min_order_amount,per_user_limit,usage_limit,used_count,is_active,valid_from,valid_to,created_at,updated_at,version,uuid,is_deleted) VALUES
(nextval('promotions_seq'),'WELCOME10','Giảm 10% tối đa 50.000đ','PERCENTAGE',10,50000,100000,1,1000,0,true,now()-interval '1 day',now()+interval '90 days',now(),now(),0,gen_random_uuid(),false),
(nextval('promotions_seq'),'GIAM20K','Giảm thẳng 20.000đ','FIXED_AMOUNT',20000,20000,150000,2,500,0,true,now()-interval '1 day',now()+interval '90 days',now(),now(),0,gen_random_uuid(),false);

END
$seed$;
