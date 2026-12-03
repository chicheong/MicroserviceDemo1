package com.demo.domain;

import com.demo.domain.enumeration.AccountType;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A MyAccount.
 */
@Table("my_account")
@org.springframework.data.elasticsearch.annotations.Document(indexName = "myaccount")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class MyAccount implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long id;

    @Column("balance")
    private BigDecimal balance;

    @Column("type")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private AccountType type;

    @org.springframework.data.annotation.Transient
    private UserInfo userInfo;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public MyAccount id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getBalance() {
        return this.balance;
    }

    public MyAccount balance(BigDecimal balance) {
        this.setBalance(balance);
        return this;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public AccountType getType() {
        return this.type;
    }

    public MyAccount type(AccountType type) {
        this.setType(type);
        return this;
    }

    public void setType(AccountType type) {
        this.type = type;
    }

    public UserInfo getUserInfo() {
        return this.userInfo;
    }

    public void setUserInfo(UserInfo userInfo) {
        if (this.userInfo != null) {
            this.userInfo.setDefaultAccount(null);
        }
        if (userInfo != null) {
            userInfo.setDefaultAccount(this);
        }
        this.userInfo = userInfo;
    }

    public MyAccount userInfo(UserInfo userInfo) {
        this.setUserInfo(userInfo);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MyAccount)) {
            return false;
        }
        return getId() != null && getId().equals(((MyAccount) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "MyAccount{" +
            "id=" + getId() +
            ", balance=" + getBalance() +
            ", type='" + getType() + "'" +
            "}";
    }
}
