package com.example.train_booking_system.dto;

import com.example.train_booking_system.entity.Train;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TrainDto {
    private Long id; private String number, fromStation, toStation;
    private int availableSeats;

    public TrainDto(Train train) {
        this.id = train.getId();
        this.number = train.getNumber();
        this.fromStation = train.getFromStation();
        this.toStation = train.getToStation();
    }
}
