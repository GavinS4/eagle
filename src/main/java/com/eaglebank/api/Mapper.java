package com.eaglebank.api;

import com.eaglebank.api.dto.CommonDtos.*;
import com.eaglebank.domain.*;

import java.util.List;

public class Mapper {

    public static Address toAddress(AddressDto dto){
        Address a = new Address();
        a.setLine1(dto.line1);
        a.setLine2(dto.line2);
        a.setLine3(dto.line3);
        a.setTown(dto.town);
        a.setCounty(dto.county);
        a.setPostcode(dto.postcode);
        return a;
    }

    public static AddressDto toAddressDto(Address a){
        AddressDto dto = new AddressDto();
        dto.line1 = a.getLine1();
        dto.line2 = a.getLine2();
        dto.line3 = a.getLine3();
        dto.town = a.getTown();
        dto.county = a.getCounty();
        dto.postcode = a.getPostcode();
        return dto;
    }

    public static UserResponse toUserResponse(User u){
        UserResponse r = new UserResponse();
        r.id = u.getId();
        r.name = u.getName();
        r.address = toAddressDto(u.getAddress());
        r.phoneNumber = u.getPhoneNumber();
        r.email = u.getEmail();
        r.createdTimestamp = u.getCreatedTimestamp();
        r.updatedTimestamp = u.getUpdatedTimestamp();
        return r;
    }

    public static BankAccountResponse toAccountResponse(Account a){
        BankAccountResponse r = new BankAccountResponse();
        r.accountNumber = a.getAccountNumber();
        r.sortCode = a.getSortCode();
        r.name = a.getName();
        r.accountType = a.getAccountType();
        r.balance = a.getBalance();
        r.currency = a.getCurrency();
        r.createdTimestamp = a.getCreatedTimestamp();
        r.updatedTimestamp = a.getUpdatedTimestamp();
        return r;
    }

    public static TransactionResponse toTxnResponse(Txn t){
        TransactionResponse r = new TransactionResponse();
        r.id = t.getId();
        r.amount = t.getAmount();
        r.currency = t.getCurrency();
        r.type = t.getType();
        r.reference = t.getReference();
        r.userId = t.getUser().getId();
        r.createdTimestamp = t.getCreatedTimestamp();
        return r;
    }

    public static ListBankAccountsResponse listAccounts(List<Account> accounts){
        ListBankAccountsResponse r = new ListBankAccountsResponse();
        r.accounts = accounts.stream().map(Mapper::toAccountResponse).toList();
        return r;
    }
}
