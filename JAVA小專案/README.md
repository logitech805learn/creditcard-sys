簡易專案 -  信用卡申辦、審核維護與交易查詢系統  (註: 前端html皆為ai協助)
此為個人練習，以 Java + Spring Boot + Spring Data JPA + MySQL

主要建構功能:
1.申辦會員 / 可再後續申辦卡片; /搭配@oneToMany
2.會員卡片與交易查詢; /搭配@ManyToOne
3.管理員是否核准卡片及keyin 會員卡號、效期等基本資料;

內容:
1.Maven 建置檔pom.xml
2.會員端簡易查詢 與 管理員端操作
3.mysql資料庫

權限檢核:
1.會員端 API 檢查會員 Session（member-id）與卡片所屬，避免非本人查詢
2.管理員端session
3.密碼雜湊比對(PasswordEncoder)
4.核准建卡(產出卡號後比對後端資料庫檢查-existsByCardNumber)避免重複
