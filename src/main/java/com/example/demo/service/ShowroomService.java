package com.example.demo.service;

import com.example.demo.exception.BusinessException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.Showroom;
import com.example.demo.repository.CarRepository;
import com.example.demo.repository.ShowroomRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ShowroomService {

    private final ShowroomRepository showroomRepository;
    private final CarRepository carRepository;

    public ShowroomService(ShowroomRepository showroomRepository, CarRepository carRepository) {
        this.showroomRepository = showroomRepository;
        this.carRepository = carRepository;
    }

    public List<Showroom> findAll() {
        return showroomRepository.findAll();
    }

    public Showroom findById(int id) {
        return showroomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Showroom", id));
    }

    public Showroom save(Showroom showroom) {
        if (!showroom.isNew()) {
            findById(showroom.getId());
        }
        if (showroomRepository.existsByName(showroom.getName().trim(), showroom.getId())) {
            throw new BusinessException("Showroom with name '" + showroom.getName() + "' already exists");
        }
        showroom.setName(showroom.getName().trim());
        return showroomRepository.save(showroom);
    }

    public void delete(int id) {
        findById(id);
        if (carRepository.countByShowroomId(id) > 0) {
            throw new BusinessException("Cannot delete a showroom that still has cars. Move or delete the cars first.");
        }
        showroomRepository.deleteById(id);
    }
}
