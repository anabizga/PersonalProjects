package com.example.UserMicroservice.domain.Email;

import com.example.UserMicroservice.domain.dto.UtilizatorCuContacteDTO;
import org.springframework.stereotype.Component;

import java.util.Observable;

@Component
public class UserChangeNotifier extends Observable {
    private static UserChangeNotifier instance;

    private UserChangeNotifier(){

    }

    public static synchronized UserChangeNotifier getInstance() {
        if (instance == null) {
            instance = new UserChangeNotifier();
        }
        return instance;
    }

    public void userUpdated(UtilizatorCuContacteDTO user) {
        setChanged();
        notifyObservers(user);
    }
}
