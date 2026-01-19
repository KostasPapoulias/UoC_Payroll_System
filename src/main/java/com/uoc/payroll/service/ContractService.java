package com.uoc.payroll.service;

import com.uoc.payroll.Db;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.SQLException;

public class ContractService {

    private static final Logger logger = LoggerFactory.getLogger(ContractService.class);
    private final Db db;

    public ContractService(Db db) {
        this.db = db;
    }

    /**
     * Creates a new contract employee using the logic defined in Db.java
     */
    public void createContract(String firstName, String lastName, String address, 
                               String phone, String maritalStatus, String bankAccount, 
                               String bankName, int departmentId, double salary, int durationMonths) throws Exception {
        
        db.signContract(
            firstName, 
            lastName, 
            address, 
            phone, 
            maritalStatus, 
            bankAccount, 
            bankName, 
            departmentId, 
            salary, 
            durationMonths
        );
        
        logger.info("Contract created successfully via ContractService");
    }
}