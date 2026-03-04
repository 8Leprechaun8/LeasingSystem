package ru.bell.navigation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.bell.controller.CarController;
import ru.bell.controller.ClientController;
import ru.bell.controller.LeasingContractController;
import ru.bell.controller.PaymentController;
import ru.bell.dto.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

@Deprecated
public class ConsoleMenuNavigation {

    /*
    private static final Logger logger = LoggerFactory.getLogger(ConsoleMenuNavigation.class);

    public static void consoleMenuNavigation() {
        CarController carController = CarController.getInstance();
        ClientController clientController = ClientController.getInstance();
        LeasingContractController leasingContractController = LeasingContractController.getInstance();
        PaymentController paymentController = PaymentController.getInstance();

        Scanner inLeasing = new Scanner(System.in);
        mainMenu: while(true) {
            System.out.println("Главное меню\n" +
                    "\n" +
                    "=== АВТОЛИЗИНГ ===\n" +
                    "1. Управление автомобилями\n" +
                    "2. Управление клиентами\n" +
                    "3. Управление договорами\n" +
                    "4. Управление платежами\n" +
                    "0. Выход\n" +
                    "Выберите действие:");
            int num = inLeasing.nextInt();
            switch (num) {
                case 1:
                    carManagement: while(true) {
                        System.out.println("1. Управление автомобилями\n" +
                                "\n" +
                                "=== АВТОМОБИЛИ ===\n" +
                                "1. Добавить автомобиль\n" +
                                "2. Список всех автомобилей\n" +
                                "3. Поиск по критериям\n" +
                                "4. Удалить автомобиль\n" +
                                "0. Назад\n" +
                                "Выберите действие:");
                        int numCarManagement = inLeasing.nextInt();
                        switch (numCarManagement) {
                            case 1:
                                try {
                                    System.out.println("=== Добавление автомобиля ===");
                                    inLeasing.nextLine();
                                    System.out.println("Введите VIN (17 символов): ");
                                    String vin = inLeasing.nextLine();
                                    System.out.println("Введите марку: ");
                                    String brand = inLeasing.nextLine();
                                    System.out.println("Введите модель: ");
                                    String model = inLeasing.nextLine();
                                    System.out.println("Год выпуска: ");
                                    Integer year = inLeasing.nextInt();
                                    System.out.println("Стоимость: ");
                                    BigDecimal price = inLeasing.nextBigDecimal();
                                    CarStatusDto carStatus = CarStatusDto.AVAILABLE;
                                    CarDto carDto = new CarDto(vin, brand, model, year, price, carStatus);
                                    CarDto savedCar = carController.addNewCar(carDto);
                                    System.out.println("Автомобиль добавлен! (Статус: " +
                                            savedCar.getCarStatus().getValue() + ")");
                                } catch (RuntimeException exception) {
                                    logger.error("Ошибка", exception);
                                }
                                break;
                            case 2:
                                try {
                                    System.out.println("=== Список автомобилей ===");
                                    List<CarDto> carList = carController.getAllCars();
                                    carList.stream().forEach(c -> {
                                        System.out.print("[VIN: " + c.getVin() + "] ");
                                        System.out.print(c.getBrand() + " ");
                                        System.out.print(c.getModel() + ", ");
                                        System.out.print(c.getYear() + "г. - ");
                                        System.out.print(c.getPrice() + " ₽ (");
                                        System.out.print(c.getCarStatus().getValue() + ")");
                                        System.out.println();
                                    });
                                } catch (RuntimeException exception) {
                                    logger.error("Ошибка", exception);
                                }
                                break;
                            case 3:
                                try {
                                    System.out.println("=== Поиск автомобиля по критериям ===");
                                    inLeasing.nextLine();
                                    System.out.println("Введите марку (если по ней фильтрация не нужна, пропустите строку): ");
                                    String brand = inLeasing.nextLine();
                                    System.out.println("Введите модель (если по ней фильтрация не нужна, пропустите строку): ");
                                    String model = inLeasing.nextLine();
                                    System.out.println("Год выпуска (если по нему фильтрация не нужна, введите ноль): ");
                                    Integer year = inLeasing.nextInt();
                                    CarCriteria carCriteria = new CarCriteria(brand, model, year);
                                    List<CarDto> carList = carController.getCarByCriteria(carCriteria);
                                    carList.stream().forEach(c -> {
                                        System.out.print("[VIN: " + c.getVin() + "] ");
                                        System.out.print(c.getBrand() + " ");
                                        System.out.print(c.getModel() + ", ");
                                        System.out.print(c.getYear() + "г. - ");
                                        System.out.print(c.getPrice() + " ₽ (");
                                        System.out.print(c.getCarStatus().getValue() + ")");
                                        System.out.println();
                                    });
                                } catch (RuntimeException exception) {
                                    logger.error("Ошибка", exception);
                                }
                                break;
                            case 4:
                                try {
                                    System.out.println("=== Удаление автомобиля ===");
                                    inLeasing.nextLine();
                                    System.out.println("Введите VIN: ");
                                    String VIN = inLeasing.nextLine();
                                    carController.deleteCar(VIN);
                                    System.out.println("Автомобиль удален!");
                                } catch (RuntimeException exception) {
                                    logger.error("Ошибка", exception);
                                }
                                break;
                            case 0:
                                break carManagement;
                            default:
                                break;
                        }
                    }
                    break;
                case 2:
                    clientManagement: while(true) {
                        System.out.println("2. Управление клиентами\n" +
                                "\n" +
                                "=== КЛИЕНТЫ ===\n" +
                                "1. Добавить клиента\n" +
                                "2. Список клиентов\n" +
                                "3. Поиск по ФИО/паспорту\n" +
                                "4. Удаление клиента\n" +
                                "0. Назад\n" +
                                "Выберите действие:");
                        int numClientManagement = inLeasing.nextInt();
                        switch (numClientManagement) {
                            case 1:
                                try {
                                    System.out.println("=== Добавление клиента ===");
                                    inLeasing.nextLine();
                                    System.out.println("Введите ФИО: ");
                                    String fio = inLeasing.nextLine();
                                    System.out.println("Введите паспортные данные (XXXX XXXXXX): ");
                                    String passport = inLeasing.nextLine();
                                    System.out.println("Введите номер телефона (+7XXXXXXXXXX): ");
                                    String phone = inLeasing.nextLine();
                                    ClientDto clientDto = new ClientDto(fio, passport, phone);
                                    ClientDto savedClient = clientController.addNewClient(clientDto);
                                    System.out.println("Клиент добавлен! (ID: " + savedClient.getId() + ")");
                                } catch (RuntimeException exception) {
                                    logger.error("Ошибка", exception);
                                }
                                break;
                            case 2:
                                System.out.println("=== Список клиентов ===");
                                try {
                                    List<ClientDto> clientList = clientController.getClientList();
                                    clientList.stream().forEach(c -> {
                                        System.out.print("[ID: " + c.getId() + "] ");
                                        System.out.print(c.getFio() + ", паспорт: ");
                                        System.out.print(c.getPassport() + ", тел.: ");
                                        System.out.print(c.getPhone());
                                        System.out.println();
                                    });
                                } catch (RuntimeException exception) {
                                    logger.error("Ошибка", exception);
                                }
                                break;
                            case 3:
                                try {
                                    System.out.println("=== Поиск клиента по критериям ===");
                                    inLeasing.nextLine();
                                    System.out.println("Введите ФИО (если по нему фильтрация не нужна, пропустите строку): ");
                                    String fio = inLeasing.nextLine();
                                    System.out.println("Введите серию и номер паспорта XXXX XXXXXX (если по ним фильтрация не нужна, пропустите строку): ");
                                    String passport = inLeasing.nextLine();
                                    ClientCriteria clientCriteria = new ClientCriteria(fio, passport);
                                    List<ClientDto> clientList = clientController.getClientByCriteria(clientCriteria);
                                    clientList.stream().forEach(c -> {
                                        System.out.print("[ID: " + c.getId() + "] ");
                                        System.out.print(c.getFio() + ", паспорт: ");
                                        System.out.print(c.getPassport() + ", тел.: ");
                                        System.out.print(c.getPhone());
                                        System.out.println();
                                    });
                                } catch (RuntimeException exception) {
                                    logger.error("Ошибка", exception);
                                }
                                break;
                            case 4:
                                try {
                                    System.out.println("=== Удаление клиента ===");
                                    inLeasing.nextLine();
                                    System.out.println("Введите id: ");
                                    Integer id = inLeasing.nextInt();
                                    clientController.deleteClient(id);
                                    System.out.println("Клиент удален!");
                                } catch (RuntimeException exception) {
                                    logger.error("Ошибка", exception);
                                }
                                break;
                            case 0:
                                break clientManagement;
                            default:
                                break;
                        }
                    }
                    break;
                case 3:
                    contractManagement: while(true) {
                        System.out.println("3. Управление договорами\n" +
                                "\n" +
                                "=== ДОГОВОРЫ ===\n" +
                                "1. Создать договор\n" +
                                "2. Активные договоры\n" +
                                "3. История по клиенту\n" +
                                "0. Назад\n" +
                                "Выберите действие:");
                        int numContractManagement = inLeasing.nextInt();
                        switch (numContractManagement) {
                            case 1:
                                try {
                                    System.out.println("=== Добавление договора ===");
                                    inLeasing.nextLine();
                                    System.out.println("Введите id клиента: ");
                                    Integer id = Integer.parseInt(inLeasing.nextLine());
                                    System.out.println("Введите ФИО клиента (если выбор происходит не по ФИО, пропустите строку): ");
                                    String fio = inLeasing.nextLine();
                                    System.out.println("Введите паспортные данные клиента (XXXX XXXXXX) (если выбор происходит не по паспорту, пропустите строку): ");
                                    String passport = inLeasing.nextLine();
                                    System.out.println("Введите номер телефона клиента (+7XXXXXXXXXX) (если выбор происходит не по номеру телефона, пропустите строку): ");
                                    String phone = inLeasing.nextLine();
                                    System.out.println("Доступные автомобили: ");
                                    carController.getAllCarsNotInLeasing().forEach(c -> {
                                        System.out.println("[VIN :" + c.getVIN() + "] " +
                                                c.getBrand() + " " + c.getModel() + " " + c.getYear() +
                                                " (" + c.getPrice() + " ₽)");
                                    });
                                    System.out.println("Введите VIN автомобиля (17 символов): ");
                                    String vin = inLeasing.nextLine();
                                    System.out.println("Введите срок договора в месяцах: ");
                                    Integer periodInMonths = inLeasing.nextInt();
                                    System.out.println("Введите первоначальный взнос: ");
                                    BigDecimal downPayment = inLeasing.nextBigDecimal();
                                    System.out.println("Введите процентную ставку, %: ");
                                    Double rate = inLeasing.nextDouble();
                                    ClientDto clientDto = new ClientDto(id, fio, passport, phone);
                                    CarDto carDto = new CarDto(vin, null, null,
                                            null, null, CarStatusDto.AVAILABLE);
                                    LeasingContractDto leasingContractDto = new LeasingContractDto(
                                            null,
                                            carDto,
                                            clientDto,
                                            periodInMonths,
                                            downPayment,
                                            rate,
                                            LeasingContractStatusDto.ACTIVE,
                                            null);
                                    LeasingContractDto savedleasingContract =
                                            leasingContractController.addLeasingContract(leasingContractDto);
                                    System.out.println("Договор создан!");
                                    System.out.println("Номер: " + savedleasingContract.getNumber());
                                    System.out.println("График платежей (аннуитет): " +
                                            savedleasingContract.calculatePaymentPerMonth() + " ₽/мес.");
                                } catch (RuntimeException exception) {
                                    logger.error("Ошибка", exception);
                                }
                                break;
                            case 2:
                                try {
                                    System.out.println("=== Просмотр активного договора ===");
                                    inLeasing.nextLine();
                                    System.out.println("Введите номер договора: ");
                                    Integer number = Integer.parseInt(inLeasing.nextLine());
                                    LeasingContractDto leasingContractDto = leasingContractController.getLeasingContractById(number);
                                    if (leasingContractDto == null) {
                                        System.out.println("Договор с заданным id неактивен или не существует");
                                    } else {
                                        System.out.println("=== ДОГОВОР " + leasingContractDto.getNumber() + " ===\n" +
                                                "--- Клиент --- \n" +
                                                "ФИО: " + leasingContractDto.getClient().getFio() + " \n" +
                                                "ID: " + leasingContractDto.getClient().getId() + " \n" +
                                                "Телефон: " + leasingContractDto.getClient().getPhone() + "\n" +
                                                "Паспорт: " + leasingContractDto.getClient().getPassport() + " \n" +
                                                "--- Автомобиль --- \n" +
                                                "Марка: " + leasingContractDto.getCar().getBrand() + " \n" +
                                                "Модель: " + leasingContractDto.getCar().getModel() + " \n" +
                                                "Год: " + leasingContractDto.getCar().getYear() + " \n" +
                                                "VIN: " + leasingContractDto.getCar().getVIN() + " \n" +
                                                "Стоимость: " + leasingContractDto.getCar().getPrice() + " ₽ \n" +
                                                "--- Договор --- \n" +
                                                "Взнос: " + leasingContractDto.getDownPayment() + " ₽ \n" +
                                                "Ставка: " + leasingContractDto.getRate() + "% годовых \n" +
                                                "Срок: " + leasingContractDto.getPeriodInMonths() + " мес. \n" +
                                                "Платежи:");
                                        leasingContractDto.getPaymentList().forEach( p -> {
                                            System.out.println(p.getNumber() + ". " +
                                                    p.getSum() + " ₽ [" + p.getPaymentStatus().getValue() + "]");
                                        });
                                        System.out.println("Статус: " +
                                                leasingContractDto.getLeasingContractStatus().getValue());
                                    }
                                } catch (RuntimeException exception) {
                                    logger.error("Ошибка", exception);
                                }
                                break;
                            case 3:
                                try {
                                    System.out.println("=== История по клиенту ===");
                                    inLeasing.nextLine();
                                    System.out.println("Введите номер клиента: ");
                                    Integer numberOfClient = Integer.parseInt(inLeasing.nextLine());
                                    List<LeasingContractDto> leasingContractDtoList =
                                            leasingContractController.getAllByClientNumber(numberOfClient);
                                    if (leasingContractDtoList != null) {
                                        leasingContractDtoList.forEach(lc -> {
                                            System.out.println(
                                                    "=== ДОГОВОР " + lc.getNumber() + " ===\n" +
                                                            "--- Клиент --- \n" +
                                                            "ID: " + lc.getClient().getId() + " \n" +
                                                            "--- Автомобиль --- \n" +
                                                            "VIN: " + lc.getCar().getVIN() + " \n" +
                                                            "Стоимость: " + lc.getCar().getPrice() + " ₽ \n" +
                                                            "--- Договор --- \n" +
                                                            "Взнос: " + lc.getDownPayment() + " ₽ \n" +
                                                            "Ставка: " + lc.getRate() + "% годовых \n" +
                                                            "Срок: " + lc.getPeriodInMonths() + " мес. \n" +
                                                            "Аннуитет: " + lc.calculatePaymentPerMonth() + " ₽ \n" +
                                                            "Статус: " + lc.getLeasingContractStatus().getValue()
                                            );
                                        });
                                    }
                                } catch (RuntimeException exception) {
                                    logger.error("Ошибка", exception);
                                }
                                break;
                            case 0:
                                break contractManagement;
                            default:
                                break;
                        }
                    }
                    break;
                case 4:
                    paymentManagement: while(true) {
                        System.out.println("4. Управление платежами\n" +
                                "\n" +
                                "=== ПЛАТЕЖИ ===\n" +
                                "1. Зарегистрировать платеж\n" +
                                "2. История по договору\n" +
                                "0. Назад\n" +
                                "Выберите действие:");
                        int numPaymentManagement = inLeasing.nextInt();
                        switch (numPaymentManagement) {
                            case 1:
                                try {
                                    System.out.println("=== Регистрация платежа ===");
                                    inLeasing.nextLine();
                                    System.out.println("Введите номер договора: ");
                                    Integer numberOfContract = Integer.parseInt(inLeasing.nextLine());
                                    PaymentDto paymentDto =
                                            paymentController.showCurrentPaymentByLeasingContractNumber(numberOfContract);
                                    Integer monthNum =
                                            paymentController.findOrderOfNotPaidPaymentByClientNumber(numberOfContract);
                                    if (monthNum != null && paymentDto != null) {
                                        System.out.println("Текущий платеж: " + paymentDto.getSum() + " ₽ (месяц " +
                                                monthNum + ")");
                                        System.out.println("Введите сумму платежа: ");
                                        BigDecimal sumOfMoney = inLeasing.nextBigDecimal();
                                        paymentController.addPaymentForLeasingContract(
                                                paymentDto.getLeasingContractNumber(), paymentDto.getNumber(),
                                                sumOfMoney);
                                        System.out.println("Платеж зачислен, статус: " +
                                                PaymentStatusDto.PAID.getValue());
                                    }
                                } catch (RuntimeException exception) {
                                    logger.error("Ошибка", exception);
                                }
                                break;
                            case 2:
                                try {
                                    System.out.println("=== История платежей по договору ===");
                                    inLeasing.nextLine();
                                    System.out.println("Введите номер договора: ");
                                    Integer numberOfContract = Integer.parseInt(inLeasing.nextLine());
                                    List<PaymentDto> paymentDtoList = paymentController
                                            .getAllPaymentsForLeasingContract(numberOfContract);
                                    if (paymentDtoList != null) {
                                        paymentDtoList.forEach(p -> {
                                            System.out.println(p.getNumber() + ". " +
                                                    p.getSum() + " ₽ [" +
                                                    p.getPaymentStatus().getValue() + "]");
                                        });
                                    }
                                } catch (RuntimeException exception) {
                                    logger.error("Ошибка", exception);
                                }
                                break;
                            case 0:
                                break paymentManagement;
                            default:
                                break;
                        }
                    }
                    break;
                case 0:
                    break mainMenu;
                default:
                    break;
            }
        }
        inLeasing.close();
    }

     */
}
