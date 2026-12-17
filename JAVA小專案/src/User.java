package training.web;
import jakarta.persistence.Entity; //對應到table
import jakarta.persistence.GeneratedValue; //  搭配 @Id，指定資料庫在新增資料時如何自動核發新的主鍵值
import jakarta.persistence.GenerationType;//提供主鍵生成策略的 列舉-如AUTO_INCREMENT 機制來自動遞增產生 ID
import jakarta.persistence.Id; // 標記在 private Long id; 欄位上方，告訴 JPA 這個欄位就是該資料表的主鍵
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;// 這個很重要 上課沒學過，[級聯操作（Cascade）]
//作用：程式碼中使用 CascadeType.ALL，代表對 Member 執行的所有 CRUD 操作（新增、修改、刪除）
//都會自動同步級聯影響到其對應的 CreditCard 資料(例如：刪除 Member 時，其附屬的 CreditCard 也會一併被刪除)
import jakarta.persistence.FetchType;// 不太懂，要問  -設定 資料加載（載入）模式
import java.util.List;// 為何載入?
import java.util.ArrayList;// 為何載入?
import jakarta.persistence.Column;

@Entity
public class User{
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private String userEmail;
    private String userDept;
    private String userPassword;
    private String userRealname;
    private String userStartdate;
    private String userStatus;

    public Long getId(){
        return this.id;
    }
    public void setId(Long id){
        this.id = id;
    }
    public String getUserEmail(){
        return this.userEmail;
    }
    public void setUserEmail(String userEmail){
        this.userEmail = userEmail;
    }
    public String getUserDept(){
        return this.userDept;
    }
    public void setUserDept(String userDept){
        this.userDept = userDept;
    }
    public String getUserPassword(){
        return this.userPassword;
    }
    public void setUserPassword(String userPassword){
        this.userPassword = userPassword;
    }
    public String getUserRealname(){
        return this.userRealname;
    }
    public void setUserRealname(String userRealname){
        this.userRealname = userRealname;
    }
    public String getUserStartdate(){
        return this.userStartdate;
    }
    public void setUserStartdate(String userStartdate){
        this.userStartdate = userStartdate;
    }
    public String getUserStatus(){
        return this.userStatus;
    }
    public void setUserStatus(String userStatus){
        this.userStatus = userStatus;
    }

}



