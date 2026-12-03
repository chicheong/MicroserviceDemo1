package com.demo.service.dto;

import com.demo.domain.enumeration.AccountType;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * A DTO for the {@link com.demo.domain.MyAccount} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class MyAccountDTO implements Serializable {

    private Long id;

    private BigDecimal balance;

    private AccountType type;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public AccountType getType() {
        return type;
    }

    public void setType(AccountType type) {
        this.type = type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MyAccountDTO)) {
            return false;
        }

        MyAccountDTO myAccountDTO = (MyAccountDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, myAccountDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "MyAccountDTO{" +
            "id=" + getId() +
            ", balance=" + getBalance() +
            ", type='" + getType() + "'" +
            "}";
    }
}
