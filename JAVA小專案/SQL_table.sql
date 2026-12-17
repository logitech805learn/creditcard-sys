SHOW DATABASES;
CREATE DATABASE newproject;
USE  newproject;
/*以下為會員基本欄位*/
CREATE TABLE member(
ID INT PRIMARY KEY AUTO_INCREMENT,
NAME VARCHAR(255) NOT NULL,
email VARCHAR (255) NOT NULL,
ID_TW VARCHAR(20),
DOB VARCHAR(15),
password VARCHAR (255),
PHONE VARCHAR(30),
ADDRESS VARCHAR (255), CREATED_AT DATETIME DEFAULT CURRENT_TIMESTAMP
);
ALTER TABLE member ADD UNIQUE INDEX uk_member_email(email);
SELECT * FROM MEMBER;
/*DELETE FROM creditcard WHERE member_id = 3;*/
/*DELETE FROM MEMBER WHERE ID=2;*/
/*UPDATE member SET ID_TW='A123456789' WHERE ID=2;*/
/*以下為--卡片--基本資料*/
CREATE TABLE creditcard(
id INT PRIMARY KEY AUTO_INCREMENT,
member_id INT NOT	 NULL, /*要做外鍵連接member.id*/
credit_limit DECIMAL(12,2) NOT NULL,
otb DECIMAL(12,2) NOT NULl,       card_type VARCHAR(10) NOT NULL,
expiry_date VARCHAR(10) NOT NULL, card_status VARCHAR(10) NOT NULL,
card_number VARCHAR(25) NOT NULL,   /*INDEX */
card_create DATETIME DEFAULT CURRENT_TIMESTAMP
);
ALTER TABLE creditcard ADD FOREIGN KEY(member_id) REFERENCES member(ID);
ALTER TABLE creditcard ADD UNIQUE INDEX card_number_index(card_number);
SELECT * FROM creditcard;
SHOW INDEX FROM creditcard;
SELECT c.id, c.member_id, m.name, c.card_number, c.card_type, c.card_status, c.credit_limit, c.otb FROM creditcard c JOIN member m ON c.member_id = m.id
WHERE c.member_id=3;
/*以下為卡片交易紀錄*/
CREATE TABLE card_transaction(
id INT PRIMARY KEY AUTO_INCREMENT, 
card_id INT NOT NULL,  /*外鍵*/
transaction_time DATETIME DEFAULT CURRENT_TIMESTAMP,
store VARCHAR(150) NOT NULL,
mcc INT NOT NULL,
trans_state INT,
amount DECIMAL(10,2) NOT NULL,
INDEX idx_cardid(card_id),
FOREIGN KEY (card_id) REFERENCES creditcard(id)
);
SELECT * FROM card_transaction;
/*以下為員工帳號*/
CREATE TABLE user(
id INT PRIMARY KEY AUTO_INCREMENT,
user_Email VARCHAR(255) NOT NULL,
user_Dept VARCHAR(60) NOT NULL,
user_RealName VARCHAR(50) NOT NULL,
user_Password VARCHAR(100) NOT NULL,
user_StartDate DATETIME DEFAULT CURRENT_TIMESTAMP,
user_Status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
);
SELECT * FROM user;
SELECT id, card_id, transaction_time, store, mcc, trans_state, amount
FROM card_transaction WHERE card_id = 1 ORDER BY transaction_time ASC;
CREATE TABLE card_application(
id INT PRIMARY KEY AUTO_INCREMENT,
member_id INT NOT NULL, /*外鍵*/
card_type VARCHAR(20) NOT NULL DEFAULT'VISA',
apply_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
INDEX idx_status(apply_status),
INDEX idx_member_id(member_id),
FOREIGN KEY (member_id)REFERENCES member(id)
);
SELECT * FROM card_application;
SELECT ca.*, m.NAME, m.email FROM card_application ca JOIN member m ON ca.member_id = m.ID; /*查提交申請卡的名單*/
/*INSERT INTO card_transaction(
    card_id,
    transaction_time,
    store,
    mcc,
    trans_state,
    amount
) VALUES
    (2, '2026-12-09 08:22:15', '7-ELEVEN 內湖門市', 5411, 1, 85.00),
    (3, '2026-12-08 12:45:30', '全聯福利中心 瑞光店', 5411, 1, 468.00),
    (2, '2026-12-07 19:10:00', 'UNIQLO 美麗華店', 5691, 1, 1490.00),
    (4, '2026-12-06 15:05:42', 'STARBUCKS 內湖洲子店', 5814, 1, 165.00),
    (2, '2026-12-05 21:18:10', 'UBER EATS', 5812, 2, 320.00),
    (3, '2026-12-04 11:33:25', 'COSTCO 內湖店', 5300, 1, 2850.00),
    (5, '2026-12-03 17:50:00', '台灣中油 內湖站', 5541, 1, 950.00),
    (2, '2026-12-02 13:14:08', 'MOMO 購物網', 5964, 1, 1280.00),
    (4, '2026-11-29 20:02:55', '威秀影城 信義店', 7832, 0, 640.00),
    (3, '2026-11-27 07:48:19', '全家便利商店 港墘店', 5411, 1, 119.00);

*/
SELECT member.NAME AS Name, member.ID_TW AS ID, creditcard.credit_limit, creditcard.otb, creditcard.card_type,
creditcard.expiry_date, creditcard.card_number, creditcard.card_status 
FROM member INNER JOIN creditcard ON member.ID = creditcard.member_id;
SELECT member.NAME AS Name, member.ID_TW AS ID, creditcard.credit_limit, creditcard.otb, creditcard.card_type, creditcard.expiry_date, 
creditcard.card_number,  creditcard.card_status FROM member INNER JOIN creditcard ON member.ID = creditcard.member_id
WHERE member.ID_TW = 'A123456789';
