package training.web;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.beans.factory.annotation.Autowired;
import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.transaction.annotation.Transactional;  //用來以宣告式管理資料庫交易 @Transactional
import java.util.concurrent.ThreadLocalRandom;//多執行緒高效能亂數產生器，避免多個執行緒同時搶奪同一個 Random 種子而造成效能瓶頸


@SpringBootApplication
@RestController //提供頁面內容- 標示為RestController  回傳直都會是jsaon格式

public class Act{
    @Autowired
    private MemberRepository memberRepository;
    
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CreditCardRepository creditCardRepository;

    @Autowired
    private CardTransactionRepository cardTransactionRepository;

    @Autowired
    private CardApplicationRepository cardApplicationRepository;

    public static void main(String[] args){
        SpringApplication.run(Act.class, args);    
    }

    private String lowEmail(String email){
        if(email==null){
            return null;
        }
        return email.trim().toLowerCase();
    }
    
    private String requireMember(HttpSession session){
        if(session==null){
            return null;
        }
        return (String) session.getAttribute("member-name");
    }
    private boolean isOkEmail(String email){
        if(email==null)return false;
        
        String emailtolower=lowEmail(email);
        int atIndex=emailtolower.indexOf('@');
        if(atIndex<=0)return false;

        String before=emailtolower.substring(0,atIndex);// ****@
        String after=emailtolower.substring(atIndex+1); // @****
        if(after.isBlank()||!after.contains("."))return false;

        boolean hasAtoZ=before.matches(".*[a-z].*");
        boolean hasNum=before.matches(".*[0-9].*");
        return hasAtoZ&&hasNum;
    }

    private boolean insertName(String name, String email, String password){  //會員註冊寫入mysql
        if(name==null||name.isBlank()||password==null||password.isBlank()||password.length()<8){
            return false;
        }
        if(!isOkEmail(email))return false;

        String lowEmail=lowEmail(email);
        Member member=memberRepository.findByEmail(lowEmail).orElse(null);
        if(member!=null){
            return false;
            }
        member=new Member();
        member.setName(name);
        member.setEmail(lowEmail);
        String encodedPassword=passwordEncoder.encode(password);
        member.setPassword(encodedPassword);   
        memberRepository.save(member);
        return true;
        }    
    @PostMapping("/member/register") //會員註冊
    public Map<String, Object> signup(@RequestParam  String name, @RequestParam String email, @RequestParam String password){
        boolean result=insertName(name, email, password);
        return Map.of("ok", result);
    }
    private String getMember(String email, String password){
        String lowEmail=lowEmail(email);
        Member member=memberRepository.findByEmail(lowEmail).orElse(null);
    if(member==null){
        return null;
    }else{
        if(passwordEncoder.matches(password, member.getPassword())){   // password使用者輸入的，後面member.getPassword為資料庫取得
            return member.getName();
        }else{
            return null;
        }        
    }
    }
    @PostMapping("/member/auth")   //會員登入  需使用HttpSession
    public Map<String, Object> signin(HttpServletRequest httpRequest, @RequestBody LoginRequest loginRequest){
        String name=getMember(loginRequest.getEmail(), loginRequest.getPassword());
        if(name==null){
            return Map.of("ok", false);
        }
        String lowEmail = lowEmail(loginRequest.getEmail());
        Member member=memberRepository.findByEmail(lowEmail(loginRequest.getEmail())).orElse(null);

        HttpSession oldSession = httpRequest.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession newSession = httpRequest.getSession(true);
        newSession.setAttribute("member-name", name);
        if(member!=null){
            newSession.setAttribute("member-id", member.getId());
        }
        return Map.of("ok", true);
    }

    @GetMapping("/member/auth") //檢查會員狀態API
    public Map<String, Object> check(HttpSession session){
        String name=(String)session.getAttribute("member-name");
        if(name==null){
            return Map.of("ok", false);
        }else{
            return Map.of("ok", true,"name", name);
        }

    }
    @DeleteMapping("/member/logout") // 會員登出
    public Map<String, Object> signout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
            }
        return Map.of("ok", true);
        }
    
    private Long requireMemberId(HttpSession session){  // 給會員登入後查卡片使用
        if(session==null)return null;
        Object memberId=session.getAttribute("member-id"); //把member-id存入memberId
        if (memberId instanceof Long) {  //檢查是否為 特定類別
            return (Long) memberId;
        }
        if (memberId instanceof Integer) {
            return ((Integer) memberId).longValue();  // 轉成Long型態
        }
        return null;
    }

    @GetMapping("/member/cards") // 會員登入後 查卡片
    public Map<String, Object> getMyCards(HttpSession session){
        Long memberId = requireMemberId(session);
        if (memberId == null) {
            return Map.of("ok", false, "message", "請先登入會員");
        }
        List<CreditCard> cards = creditCardRepository.findByMemberId(memberId);
        return Map.of("ok", true, "cards", cards);
    }
    @GetMapping("/member/cards/{cardId}/transactions") //取得交易紀錄 {cardId} 路徑變數 配合@PathVariable
    public Map<String, Object> getCardTransactions(@PathVariable Long cardId, HttpSession session) {
        Long memberId = requireMemberId(session);
        if (memberId == null) {
            return Map.of("ok", false, "message", "請先登入會員");
        }
        CreditCard card=creditCardRepository.findById(cardId).orElse(null);
        if(card==null){
            return Map.of("ok", false, "message", "找不到卡片");
        }
        if(card.getMember()==null||!memberId.equals(card.getMember().getId())){
            return Map.of("ok", false, "message", "讀取資料錯誤");
        }
        List<CardTransaction> transactions=cardTransactionRepository.findByCreditCard_IdOrderByTransactionTimeDesc(cardId);
            return Map.of(
                "ok", true,
                "cardId", cardId,
                "cardNumber", card.getCardNumber(),
                "transactions", transactions
            );
    }
    @PostMapping("/member/card-applications") //會員申請卡片
    public Map<String,Object> applyCard(@RequestParam(defaultValue = "VISA") String cardType, HttpSession session){
        Long memberId=requireMemberId(session);
        if(memberId==null){
            return Map.of("ok", false, "message", "請先登入會員");
        }
        Member member=memberRepository.findById(memberId).orElse(null);
        if(member==null){
            return Map.of("ok", false, "message", "找不到會員資料");
        }

        CardApplication newApply=new CardApplication();
        newApply.setMember(member);
        newApply.setCardType(cardType.trim().toUpperCase());
        newApply.setApplyStatus("PENDING");
        cardApplicationRepository.save(newApply);
        return Map.of("ok", true, "message", "已送出，處理中(約2-3個工作天)");
        }

/*----------------------------------------------------------------------------*/
    /*----系統使用者----*/ 
    private String requireAdmin(HttpSession session){   //「管理者新增／匯入卡片交易紀錄」判斷目前 Session 是否有管理員登入
        if(session==null){
            return null;
        }
        return (String) session.getAttribute("admin-email");
    }

    private String getUseremail(String useremail, String password) { //比對與資料庫帳密是否一樣
        if (useremail == null || password == null) {
            return null;
            }
        String normalEmail = lowEmail(useremail);
        User user = userRepository.findByUserEmail(normalEmail).orElse(null);
        if (user == null) {
         return null;
        }
        if (!"ACTIVE".equals(user.getUserStatus())){
            return null;
        }
        if (passwordEncoder.matches(password, user.getUserPassword())){
            return user.getUserEmail();
            }
            return null;
    }
    @PostMapping("/api/admin/login") //系統使用者登入
    public Map<String, Object> adminSignin(HttpServletRequest httpRequest, @RequestBody AdminLoginRequest adminLoginRequest) {
        if (adminLoginRequest == null) {
            return Map.of("ok", false);
        }
        String useremail = getUseremail(adminLoginRequest.getUseremail(), adminLoginRequest.getPassword());
        if (useremail == null) {
            return Map.of("ok", false);
        }
        HttpSession oldSession = httpRequest.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession newSession = httpRequest.getSession(true);
        newSession.setAttribute("admin-email", useremail);
        return Map.of("ok", true);
    }

    @GetMapping("/api/admin/login")  //系統登入驗證
    public Map<String, Object> adminCheck(HttpSession session) {
        if (session == null) {
            return Map.of("ok", false);
        }
        String useremail = (String) session.getAttribute("admin-email");
        if (useremail == null) {
            return Map.of("ok", false);
        }
        return Map.of("ok", true, "email", useremail);
    }

    @DeleteMapping("/api/admin/login")
    public Map<String, Object> adminSignout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return Map.of("ok", true);
    }
    //產出卡號
    private String getUniqueCardNumber(){  
        String [] firstFourNum={"3566","4428","5543"};
        int maxTimes=100;
        int times=0;
        while(times<maxTimes){
            times++;
            String tempCard=firstFourNum[ThreadLocalRandom.current().nextInt(3)];
            int part1=ThreadLocalRandom.current().nextInt(10000);
            int part2=ThreadLocalRandom.current().nextInt(10000);
            int part3=ThreadLocalRandom.current().nextInt(10000);
            String candidate=String.format("%s-%04d-%04d-%04d", tempCard, part1, part2, part3);
            //%字元  s-String  d=Decimal integer
            if(!creditCardRepository.existsByCardNumber(candidate)){
                return candidate;
                }
        }
        throw new RuntimeException("請重新再試");
    }
    @GetMapping("/api/admin/get-cardnumber")
    public Map<String, Object> getCardNumber(HttpSession session){
        if(requireAdmin(session)==null){
            return Map.of("ok",false,"message", "未登入");
        }
        try{
            String cardNumber=getUniqueCardNumber();
            return Map.of("ok", true, "cardNumber", cardNumber);
        }catch(RuntimeException e){
            return Map.of("ok", false, "message", e.getMessage());
        }
    }

    @GetMapping("/api/admin/card-applications")  //取得申請資料
    public Map<String,Object> getNewApply(HttpSession session){
        if(requireAdmin(session)==null){
            return Map.of("ok",false,"message", "未登入");
        }
        List<CardApplication> pendApply=
        cardApplicationRepository.findByApplyStatusOrderByCreatedAtAsc("PENDING");
        return Map.of("ok", true, "applications", pendApply);
    }

    @PostMapping("/api/admin/card-applications/{applicationId}/approve")
    @Transactional
    public Map<String, Object> approveCardApplication(
        @PathVariable Long applicationId,
        @RequestParam String idTw,
        @RequestParam String cardType,
        @RequestParam String cardNumber,
        @RequestParam(defaultValue="80000.00") BigDecimal creditLimit,
        @RequestParam String expiryDate,
        HttpSession session){
        if(requireAdmin(session)==null){
            return Map.of("ok", false, "message", "未登入");
        }
        if(idTw==null||idTw.isBlank()||cardNumber==null||cardNumber.isBlank()){
            return Map.of("ok", false, "message", "身分證字號與卡號為必填");
        }
        if(creditLimit==null||creditLimit.compareTo(BigDecimal.ZERO)<=0){
            return Map.of("ok", false, "message", "信用額度必須大於 0");
        }
        CardApplication app=cardApplicationRepository.findById(applicationId).orElse(null);
        if(app==null){
            return Map.of("ok", false, "message", "找不到申請表單");
        }
        if(!"PENDING".equals(app.getApplyStatus())){
            return Map.of("ok", false, "message", "此申請單已處理，目前狀態：" + app.getApplyStatus());
        }
        Member member=app.getMember();
        if(member==null){
            return Map.of("ok", false, "message", "缺會員資料");
        }
        String cleanIdTw=idTw.trim().toUpperCase();
        String cleanCardNumber=cardNumber.trim();
        String cleanCardType=(cardType == null||cardType.isBlank())
            ? ((app.getCardType() == null || app.getCardType().isBlank()) ? "VISA" : app.getCardType().trim().toUpperCase())
            : cardType.trim().toUpperCase();

        if(creditCardRepository.existsByCardNumber(cleanCardNumber)){
            return Map.of("ok", false, "message", "此卡號已存在，請重新產生卡號");
        }
        //維護並儲存會員 ID
        member.setIdTw(cleanIdTw);
        memberRepository.save(member);

        //使用維護頁產生的卡號建立 CreditCard
        CreditCard newCard = new CreditCard();
        newCard.setMember(member);
        newCard.setCardNumber(cleanCardNumber);
        newCard.setCardType(cleanCardType);
        newCard.setCreditLimit(creditLimit);
        newCard.setOtb(creditLimit);
        newCard.setExpiryDate(expiryDate.trim());
        newCard.setCardStatus("ACTIVE");
        creditCardRepository.save(newCard);

        // 更新申請狀態
        app.setApplyStatus("APPROVED");
        cardApplicationRepository.save(app);
        return Map.of("ok", true, "message", "approve", "cardNumber", cleanCardNumber);
    }
    
    @DeleteMapping("/api/admin/card-applications/{applicationId}")
    @Transactional
    public Map<String, Object> deleteCardApplication(@PathVariable Long applicationId, HttpSession session){
        if(requireAdmin(session)==null){
            return Map.of("ok", false, "message", "未登入");
        }
        CardApplication app=cardApplicationRepository.findById(applicationId).orElse(null);
        if(app==null){
            return Map.of("ok", false, "message", "找不到申請表單");
        }
        if("APPROVED".equals(app.getApplyStatus())){
            return Map.of("ok", false, "message", "已核准的申請單無法刪除");
        }
        cardApplicationRepository.delete(app);
        return Map.of("ok", true, "message", "已刪除 #" + applicationId);
    }
}