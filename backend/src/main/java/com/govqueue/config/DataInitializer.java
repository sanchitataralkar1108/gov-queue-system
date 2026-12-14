package com.govqueue.config;

import com.govqueue.entity.*;
import com.govqueue.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Automatically seeds initial master data, government offices, desks with QR codes,
 * default staff/admin users, and demo queue tokens when the database is empty.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final OfficeRepository officeRepository;
    private final DepartmentRepository departmentRepository;
    private final DeskRepository deskRepository;
    private final ServiceRepository serviceRepository;
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final QueueTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(OfficeRepository officeRepository,
                           DepartmentRepository departmentRepository,
                           DeskRepository deskRepository,
                           ServiceRepository serviceRepository,
                           UserRepository userRepository,
                           AppointmentRepository appointmentRepository,
                           QueueTokenRepository tokenRepository,
                           PasswordEncoder passwordEncoder) {
        this.officeRepository = officeRepository;
        this.departmentRepository = departmentRepository;
        this.deskRepository = deskRepository;
        this.serviceRepository = serviceRepository;
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (officeRepository.count() > 0) {
            System.out.println(">> Database already contains offices. Skipping initial data seeding.");
            return;
        }

        System.out.println(">> Database is fresh. Seeding Government Offices, Desks with QR codes, and default accounts...");

        // 1. Office 1: Tehsildar Office
        GovernmentOffice tehsildar = new GovernmentOffice(
                "tehsildar",
                "Tehsildar / Taluk Revenue Office",
                "REV",
                "Revenue administration, caste certificates, income verification, land records & farmer welfare.",
                "Civil Lines, Sub-Divisional Complex, Block A",
                "09:30 AM - 05:00 PM (Mon-Sat)"
        );
        officeRepository.save(tehsildar);

        Department revCert = new Department("dept-rev-cert", "Certificates & Social Welfare", tehsildar);
        departmentRepository.save(revCert);

        Desk desk1 = new Desk("desk-1", "Desk 1 - Revenue Certificates", "Officer R. Sharma",
                "Nayab Tehsildar", "GOV-TEH-DESK-01", revCert, tehsildar);
        desk1.setCurrentServingToken("REV-102");
        deskRepository.save(desk1);

        serviceRepository.save(new ServiceEntity("srv-income", "Income Certificate", 10, revCert));
        serviceRepository.save(new ServiceEntity("srv-caste", "Caste & Community Certificate", 12, revCert));
        serviceRepository.save(new ServiceEntity("srv-domicile", "Domicile / Residence Certificate", 10, revCert));

        Department revLand = new Department("dept-rev-land", "Land Records & Mutation", tehsildar);
        departmentRepository.save(revLand);

        Desk desk2 = new Desk("desk-2", "Desk 2 - Land Mutation & Records", "Officer S. Patil",
                "Revenue Inspector (RI)", "GOV-TEH-DESK-02", revLand, tehsildar);
        desk2.setCurrentServingToken("REV-201");
        deskRepository.save(desk2);

        serviceRepository.save(new ServiceEntity("srv-mutation", "Property Mutation / 7-12 Extract", 15, revLand));
        serviceRepository.save(new ServiceEntity("srv-land-map", "Certified Cadastral Map", 15, revLand));

        // 2. Office 2: Regional Transport Office (RTO)
        GovernmentOffice rto = new GovernmentOffice(
                "rto",
                "Regional Transport Office (RTO)",
                "RTO",
                "Driving licenses, learner permits, vehicle registration, fitness certificates & transfers.",
                "Transport Nagar, Sector 4, Ring Road",
                "10:00 AM - 05:30 PM (Mon-Fri)"
        );
        officeRepository.save(rto);

        Department rtoDl = new Department("dept-rto-dl", "Driving License Branch", rto);
        departmentRepository.save(rtoDl);

        Desk desk3 = new Desk("desk-3", "Desk 3 - Driving License & Renewals", "Officer M. Verma",
                "Motor Vehicle Inspector", "GOV-RTO-DESK-03", rtoDl, rto);
        desk3.setCurrentServingToken("RTO-301");
        deskRepository.save(desk3);

        serviceRepository.save(new ServiceEntity("srv-dl-renew", "Driving License Renewal", 10, rtoDl));
        serviceRepository.save(new ServiceEntity("srv-learner", "Learner's License Verification", 8, rtoDl));
        serviceRepository.save(new ServiceEntity("srv-dl-intl", "International Driving Permit", 12, rtoDl));

        Department rtoVeh = new Department("dept-rto-veh", "Vehicle Registration & Permits", rto);
        departmentRepository.save(rtoVeh);

        Desk desk4 = new Desk("desk-4", "Desk 4 - Vehicle RC & NOC", "Officer K. Rao",
                "Assistant RTO", "GOV-RTO-DESK-04", rtoVeh, rto);
        desk4.setCurrentServingToken("RTO-402");
        deskRepository.save(desk4);

        serviceRepository.save(new ServiceEntity("srv-rc-transfer", "Transfer of Vehicle Ownership (RC)", 15, rtoVeh));
        serviceRepository.save(new ServiceEntity("srv-rc-noc", "Vehicle NOC for Other State", 12, rtoVeh));

        // 3. Office 3: Municipal Corporation
        GovernmentOffice municipal = new GovernmentOffice(
                "municipal",
                "Municipal Corporation",
                "MUN",
                "Property tax, trade licenses, building plan approval, water supply & vital records.",
                "Nagar Nigam Bhavan, Central Square",
                "09:30 AM - 05:00 PM (Mon-Sat)"
        );
        officeRepository.save(municipal);

        Department munTax = new Department("dept-mun-tax", "Property & Commercial Tax", municipal);
        departmentRepository.save(munTax);

        Desk desk5 = new Desk("desk-5", "Desk 5 - Property Tax Assessment", "Officer A. Gupta",
                "Tax Revenue Collector", "GOV-MUN-DESK-05", munTax, municipal);
        desk5.setCurrentServingToken("MUN-501");
        deskRepository.save(desk5);

        serviceRepository.save(new ServiceEntity("srv-prop-tax", "Property Tax Payment & Assessment", 10, munTax));
        serviceRepository.save(new ServiceEntity("srv-trade-lic", "New Commercial Trade License", 15, munTax));

        Department munCivic = new Department("dept-mun-civic", "Birth, Death & Public Health", municipal);
        departmentRepository.save(munCivic);

        Desk desk6 = new Desk("desk-6", "Desk 6 - Vital Statistics & Health", "Officer P. Joshi",
                "Health Officer & Registrar", "GOV-MUN-DESK-06", munCivic, municipal);
        desk6.setCurrentServingToken("MUN-602");
        deskRepository.save(desk6);

        serviceRepository.save(new ServiceEntity("srv-birth-cert", "Birth Certificate Registration", 8, munCivic));
        serviceRepository.save(new ServiceEntity("srv-death-cert", "Death Certificate Registration", 8, munCivic));
        serviceRepository.save(new ServiceEntity("srv-water-conn", "Municipal Water Connection", 12, munCivic));

        // 4. Default Seed Users (Admin, Staff per Desk, Citizen)
        userRepository.save(new User("District Executive Admin", "admin@govqueue.in", "9999900000",
                passwordEncoder.encode("admin123"), Role.ADMIN, null));
        userRepository.save(new User("District Magistrate Admin", "admin@district.gov.in", "9999900000",
                passwordEncoder.encode("admin123"), Role.ADMIN, null));

        // Department Desk Officers (One account per physical counter desk)
        userRepository.save(new User("Officer R. Sharma", "sharma@district.gov.in", "9999900001",
                passwordEncoder.encode("sharma123"), Role.STAFF, "desk-1"));
        userRepository.save(new User("Officer R. Sharma", "officer1@district.gov.in", "9999900001",
                passwordEncoder.encode("staff123"), Role.STAFF, "desk-1"));

        userRepository.save(new User("Officer S. Patil", "patil@district.gov.in", "9999900002",
                passwordEncoder.encode("patil123"), Role.STAFF, "desk-2"));

        userRepository.save(new User("Officer A. Verma", "verma@rto.gov.in", "9999900003",
                passwordEncoder.encode("verma123"), Role.STAFF, "desk-3"));

        userRepository.save(new User("Officer P. Kulkarni", "kulkarni@rto.gov.in", "9999900004",
                passwordEncoder.encode("kulkarni123"), Role.STAFF, "desk-4"));

        userRepository.save(new User("Officer M. Joshi", "joshi@municipal.gov.in", "9999900005",
                passwordEncoder.encode("joshi123"), Role.STAFF, "desk-5"));

        userRepository.save(new User("Officer K. Shinde", "shinde@municipal.gov.in", "9999900006",
                passwordEncoder.encode("shinde123"), Role.STAFF, "desk-6"));

        // Default Sample Citizen
        userRepository.save(new User("Citizen Rahul Sen", "citizen@gmail.com", "9876543210",
                passwordEncoder.encode("citizen123"), Role.CITIZEN, null));

        // 5. Sample Initial Appointments
        appointmentRepository.save(new Appointment(
                "APT-20261102-8921", "Rahul Sen", "9876543210", "XXXX-XXXX-1234",
                "tehsildar", "dept-rev-cert", "desk-1", "Income Certificate",
                "2026-11-02", "10:30 AM - 11:00 AM"
        ));

        appointmentRepository.save(new Appointment(
                "APT-20261102-4423", "Priya Nair", "9823456789", "XXXX-XXXX-5678",
                "rto", "dept-rto-dl", "desk-3", "Driving License Renewal",
                "2026-11-02", "11:00 AM - 11:30 AM"
        ));

        // 6. Sample Initial Queue Tokens
        QueueToken t1 = new QueueToken("REV-101", "desk-1", "tehsildar", "dept-rev-cert",
                "Amitabh Banerjee", "Income Certificate", null);
        t1.setStatus(TokenStatus.COMPLETED);
        t1.setCalledAt(LocalDateTime.now().minusMinutes(25));
        t1.setCompletedAt(LocalDateTime.now().minusMinutes(10));
        tokenRepository.save(t1);

        QueueToken t2 = new QueueToken("REV-102", "desk-1", "tehsildar", "dept-rev-cert",
                "Sunita Roy", "Caste & Community Certificate", null);
        t2.setStatus(TokenStatus.SERVING);
        t2.setCalledAt(LocalDateTime.now().minusMinutes(5));
        tokenRepository.save(t2);

        QueueToken t3 = new QueueToken("REV-103", "desk-1", "tehsildar", "dept-rev-cert",
                "Vikas Deshmukh", "Income Certificate", null);
        t3.setStatus(TokenStatus.WAITING);
        tokenRepository.save(t3);

        QueueToken t4 = new QueueToken("REV-104", "desk-1", "tehsildar", "dept-rev-cert",
                "Ananya Mehta", "Domicile / Residence Certificate", null);
        t4.setStatus(TokenStatus.WAITING);
        tokenRepository.save(t4);

        QueueToken t5 = new QueueToken("RTO-301", "desk-3", "rto", "dept-rto-dl",
                "Karan Johar", "Driving License Renewal", null);
        t5.setStatus(TokenStatus.SERVING);
        t5.setCalledAt(LocalDateTime.now().minusMinutes(4));
        tokenRepository.save(t5);

        QueueToken t6 = new QueueToken("MUN-501", "desk-5", "municipal", "dept-mun-tax",
                "Meenakshi Sundaram", "Property Tax Payment & Assessment", null);
        t6.setStatus(TokenStatus.SERVING);
        t6.setCalledAt(LocalDateTime.now().minusMinutes(2));
        tokenRepository.save(t6);

        System.out.println(">> Initial seeding completed successfully!");
    }
}
