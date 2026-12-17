package training.web;
import jakarta.persistence.Entity;  // 引入 JPA 的工具可供連結到 MYSQL
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;  // ID → 定義主鍵
import jakarta.persistence.OneToMany;// 以下因使用了@OneToMany, CascadeType, FetchType, List, ArrayList, CreditCard
import jakarta.persistence.CascadeType;
import jakarta.persistence.FetchType;
import java.util.List;
import java.util.ArrayList;
//可以使用import lombok.Getter; import lombok.Setter; import lombok.ToString;

@Entity
public class Member{
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY )
    private Long id;
    private String name;
    private String email;
    private String password;
    private String idTw;

    //下方為會員需與信卡做連結
    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CreditCard> creditCard = new ArrayList<>();
    //
    
    public Long getId(){
        return this.id;
    }
    public void setId(Long id){
        this.id = id;
    }
    public String getName(){
        return this.name;
    }
    public void setName(String name){
        this.name = name;
    }
    public String getEmail(){
        return this.email;
    }
    public void setEmail(String email){
        this.email = email;
    }
    public String getPassword(){
        return this.password;
    }
    public void setPassword(String password){
        this.password = password;
    }
    public String getIdTw(){
        return this.idTw;
    }
    public void setIdTw(String idTw){
        this.idTw = idTw;
    }
    public List<CreditCard> getCreditCard(){
        return creditCard;
    }
    public void setCreditCard(List<CreditCard> creditCard) { this.creditCard = creditCard;
    }
}