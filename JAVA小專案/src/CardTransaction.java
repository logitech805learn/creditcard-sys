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
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name="card_transaction")
public class CardTransaction{
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id", nullable = false)
    private CreditCard creditCard;

    @Column(name = "transaction_time")
    private LocalDateTime transactionTime;

    @Column(name = "store", nullable = false, length = 150)
    private String store;

    @Column(name = "mcc", nullable = false)
    private Integer mcc;

    @Column(name = "trans_state")
    private Integer transState;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    public Long getId(){
        return id;
    }
    public void setId(Long id){
        this.id = id;
    }

    public CreditCard getCreditCard(){
        return creditCard;
    }
    public void setCreditCard(CreditCard creditCard){
        this.creditCard = creditCard;
    }

    public LocalDateTime getTransactionTime(){
        return transactionTime;
    }
    public void setTransactionTime(LocalDateTime transactionTime){
        this.transactionTime = transactionTime;
    }

    public String getStore(){
        return store;
    }
    public void setStore(String store){
        this.store = store;
    }

    public Integer getMcc(){
        return mcc;
    }
    public void setMcc(Integer mcc){
        this.mcc = mcc;
    }

    public Integer getTransState(){
        return transState;
    }
    public void setTransState(Integer transState){
        this.transState = transState;
    }

    public BigDecimal getAmount(){
        return amount;
    }
    public void setAmount(BigDecimal amount){
        this.amount = amount;
    }
}