package training.web;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.FetchType;
import com.fasterxml.jackson.annotation.JsonIgnore;


@Entity
@Table(name="creditcard")
public class CreditCard{
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY )
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="member_id", nullable=false)
    private Member member;

    @Column(name="credit_limit", nullable=false, precision=10, scale=2)
    private BigDecimal creditLimit;

    @Column(name = "otb", nullable=false, precision=10, scale=2)
    private BigDecimal otb;

    @Column(name = "card_type", nullable=false, length=10)  
    private String cardType; 

    @Column(name = "expiry_date", nullable=false, length=15)  
    private String expiryDate;

    @Column(name = "card_status", nullable=false, length=8)
    private String cardStatus;  
    
    @Column(name = "card_number", nullable=false, length=25, unique=true)
    private String cardNumber;
    
    @Column(name = "card_create", updatable = false)
    private LocalDateTime cardCreate;  

    @PrePersist
    protected void onCreate() {
        if (this.cardCreate==null) {
            this.cardCreate = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public Member getMember() {
        return member;
    }
    public void setMember(Member member) {
        this.member = member;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }
    public void setCreditLimit(BigDecimal creditLimit) {
        this.creditLimit = creditLimit;
    }

    public BigDecimal getOtb() {
        return otb;
    }
    public void setOtb(BigDecimal otb) {
        this.otb = otb;
    }

    public String getCardType() {
        return cardType;
    }
    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public String getExpiryDate() {
        return expiryDate;
    }
    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getCardStatus() {
        return cardStatus;
    }
    public void setCardStatus(String cardStatus) {
        this.cardStatus = cardStatus;
    }

    public String getCardNumber() {
        return cardNumber;
    }
    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }
    
    public LocalDateTime getCardCreate() {
        return cardCreate;
    }
    public void setCardCreate(LocalDateTime cardCreate) {
        this.cardCreate = cardCreate;
    }
    
}