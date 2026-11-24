package org.example.parkinglot.ejb;

import jakarta.ejb.EJBException;
import jakarta.ejb.Stateless;
import jakarta.jws.soap.SOAPBinding;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.example.parkinglot.common.CarDto;
import org.example.parkinglot.entities.Cars;
import org.example.parkinglot.entities.User;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.logging.Logger;

@Stateless
public class CarsBean {
    private static final Logger LOG = Logger.getLogger(CarsBean.class.getName());
    @PersistenceContext
    EntityManager entityManager;
    List<Cars> carsList;
    public List<CarDto> copyCarsToDto(List<Cars>carList) {
        List<CarDto> dtoList = new ArrayList<>();
        for(Cars c : carList){
            Long carId=c.getId();
            String licensePlate=c.getLicensePlate();
            dtoList.add(new CarDto(licensePlate,carId, c.getParkingSpot(), c.getOwner().getUsername()));
        }
        return dtoList;
    }
    public List<CarDto> findAllCars(){
        LOG.info("findAllCars");
        try{
            TypedQuery<Cars> typedQuery=entityManager.createQuery("SELECT c FROM Cars c", Cars.class);
            List<Cars> cars=typedQuery.getResultList();
            return copyCarsToDto(cars);
        }
        catch(Exception ex){
            throw new EJBException(ex);
        }
    }
    public void createCar(String licensePlate, String parkingSpot, Long userId) {
        LOG.info("createCar");
        Cars car=new Cars();
        car.setLicensePlate(licensePlate);
        car.setParkingSpot(parkingSpot);

        User user=entityManager.find(User.class, userId);
        user.getCars().add(car);
        car.setOwner(user);

        entityManager.persist(car);
    }
    public CarDto findById(Long carId) {
        LOG.info("findById");
        try {
            Cars car = entityManager.find(Cars.class, carId);
            if (car == null) {
                return null;
            }
            return new CarDto(car.getLicensePlate(),car.getId(),  car.getParkingSpot(), car.getOwner().getUsername());
        } catch (Exception ex) {
            throw new EJBException(ex);
        }
    }
    public void updateCar(Long carId, String licensePlate, String parkingSpot, Long userId) {
        LOG.info("updateCar");

        Cars car=entityManager.find(Cars.class, carId);
        car.setLicensePlate(licensePlate);
        car.setParkingSpot(parkingSpot);

        User oldUser=car.getOwner();
        oldUser.getCars().remove(car);

        User user=entityManager.find(User.class, userId);
        user.getCars().add(car);
        car.setOwner(user);
    }
    public void deleteCarsByIds(Collection<Long> carIds) {
        LOG.info("deleteCarsByIds");

        for (Long carId : carIds) {
            Cars car = entityManager.find(Cars.class, carId);
            entityManager.remove(car);
        }
    }
}
