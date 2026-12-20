package model;

import exception.BankException;

/** Interface: anything that can receive and give out money. */
public interface Transactable {
    void deposit(double amount) throws BankException;

    void withdraw(double amount) throws BankException;
}
