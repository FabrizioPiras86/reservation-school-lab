package com.fabriziopiras.schoolroombooking.config;

import com.fabriziopiras.schoolroombooking.model.Reservation;
import com.fabriziopiras.schoolroombooking.model.ReservationStatus;
import com.fabriziopiras.schoolroombooking.model.Room;
import com.fabriziopiras.schoolroombooking.model.RoomType;
import com.fabriziopiras.schoolroombooking.repository.ReservationRepository;
import com.fabriziopiras.schoolroombooking.repository.RoomRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.time.LocalTime;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(RoomRepository roomRepository, ReservationRepository reservationRepository) {
        return args -> {
            if (!roomRepository.findAll().isEmpty()) {
                return;
            }

            Room aula1A = roomRepository.save(new Room(null, "Aula 1A", RoomType.CLASSROOM, 24, "Lavagna, proiettore", true));
            Room aulaMagna = roomRepository.save(new Room(null, "Aula Magna", RoomType.CLASSROOM, 80, "Amplificazione, schermo, videoproiettore", true));
            Room labInfo = roomRepository.save(new Room(null, "Laboratorio Informatica 1", RoomType.LABORATORY, 20, "PC, rete, monitor 24\"", true));
            Room labLingue = roomRepository.save(new Room(null, "Laboratorio Linguistico", RoomType.LABORATORY, 18, "Cuffie, console audio", false));
            Room aula2B = roomRepository.save(new Room(null, "Aula 2B", RoomType.CLASSROOM, 26, "Lavagna, LIM", true));
            Room labScienze = roomRepository.save(new Room(null, "Laboratorio Scienze", RoomType.LABORATORY, 16, "Microscopi, vetreria, banco esperimenti", true));

            LocalDate today = LocalDate.now();

            reservationRepository.save(new Reservation(null, aula1A.getId(), aula1A.getName(), "Prof.ssa Martina Rossi", "3A",
                    today.plusDays(1), LocalTime.of(8, 0), LocalTime.of(9, 30), "Lezione di matematica", null, ReservationStatus.ACTIVE));
            reservationRepository.save(new Reservation(null, aula1A.getId(), aula1A.getName(), "Prof. Luca Bianchi", "4C",
                    today.plusDays(1), LocalTime.of(10, 0), LocalTime.of(12, 0), "Recupero di fisica", "Uso del proiettore", ReservationStatus.ACTIVE));
            reservationRepository.save(new Reservation(null, aulaMagna.getId(), aulaMagna.getName(), "Segreteria didattica", "Istituto",
                    today.plusDays(2), LocalTime.of(14, 0), LocalTime.of(16, 0), "Incontro orientamento", null, ReservationStatus.ACTIVE));
            reservationRepository.save(new Reservation(null, labInfo.getId(), labInfo.getName(), "Prof.ssa Elena Conti", "5B",
                    today.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0), "Laboratorio di informatica", "Verifica pratica", ReservationStatus.ACTIVE));
            reservationRepository.save(new Reservation(null, aula2B.getId(), aula2B.getName(), "Prof. Andrea Neri", "2A",
                    today, LocalTime.of(11, 0), LocalTime.of(12, 30), "Colloquio con il consiglio di classe", null, ReservationStatus.ACTIVE));
            reservationRepository.save(new Reservation(null, labScienze.getId(), labScienze.getName(), "Prof.ssa Chiara Greco", "1D",
                    today.plusDays(3), LocalTime.of(8, 30), LocalTime.of(10, 0), "Esperimento di chimica", null, ReservationStatus.ACTIVE));
            reservationRepository.save(new Reservation(null, aulaMagna.getId(), aulaMagna.getName(), "Dipartimento umanistico", "Docenti",
                    today.plusDays(2), LocalTime.of(16, 15), LocalTime.of(17, 30), "Riunione dipartimento", null, ReservationStatus.CANCELLED));
            reservationRepository.save(new Reservation(null, labInfo.getId(), labInfo.getName(), "Prof. Marco De Santis", "3C",
                    today.plusDays(4), LocalTime.of(13, 0), LocalTime.of(15, 0), "Esercitazione software", null, ReservationStatus.ACTIVE));
        };
    }
}
