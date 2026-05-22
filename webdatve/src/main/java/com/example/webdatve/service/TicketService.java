package com.example.webdatve.service;

import com.example.webdatve.repository.HoaDonRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TicketService {

    @Autowired
    private HoaDonRepository hoaDonRepo;

    @Transactional
    public void cancelTicket(int id){
        hoaDonRepo.cancelTicket(id);
    }
}
