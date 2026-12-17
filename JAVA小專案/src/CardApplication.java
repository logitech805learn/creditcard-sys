package training.web;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;//
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import jakarta.persistence.Transient;

@Entity
@Table(name="card_application")
public class CardApplication{
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    
    @JsonIgnore
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="member_id", nullable=false)
    private Member member;

    @Column(name="card_type", nullable=false, length=20)
    private String cardType;

    @Column(name="apply_status", nullable=false, length=20)
    private String applyStatus;
    
    @Column(name="created_at", updatable=false)
    private LocalDateTime createdAt;

    @PrePersist  //在執行jpa  insert前 用此方法
    protected void onCreate() {
        if (this.applyStatus==null) {
            this.applyStatus="PENDING";
        }
        if (this.createdAt==null) {
            this.createdAt=LocalDateTime.now();
        }
    }

    public Long getId(){
        return id;
    }
    public void setId(Long id){
        this.id=id;
    }
    public Member getMember(){
        return member;
    }
    public void setMember(Member member){
        this.member=member;
    }
    public String getCardType(){
        return cardType;
    }
    public void setCardType(String cardType){
        this.cardType=cardType;
    }
    public String getApplyStatus(){
        return applyStatus;
    }
    public void setApplyStatus(String applyStatus){
        this.applyStatus=applyStatus;
    }

    public LocalDateTime getCreatedAt(){
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt){
        this.createdAt=createdAt;
    }
    
    //  以下為告訴持久層框架忽略某個屬性   不要把它映射到資料表欄位或存進資料庫  //
    @Transient
    public Long getMemberId(){
        return member!=null ?member.getId():null;
    }

    @Transient
    public String getMemberName(){
        return member!=null ?member.getName():null;
    }

    @Transient
    public String getMemberEmail(){
        return member !=null?member.getEmail():null;
    }
}