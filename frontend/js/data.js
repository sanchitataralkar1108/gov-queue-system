/**
 * Government Office Queue Management System (GovQueue)
 * Initial Mock Data Definitions
 * 
 * Note: When the Java Spring Boot + PostgreSQL backend is integrated,
 * these entities will map directly to Spring Boot @Entity classes:
 * - Office.java
 * - Department.java
 * - Desk.java
 * - ServiceType.java
 * - Appointment.java
 * - QueueToken.java
 */

const DEFAULT_OFFICES = [
  {
    id: "tehsildar",
    name: "Tehsildar / Taluk Revenue Office",
    code: "REV",
    description: "Revenue administration, caste certificates, income verification, land records & farmer welfare.",
    address: "Civil Lines, Sub-Divisional Complex, Block A",
    operatingHours: "09:30 AM - 05:00 PM (Mon-Sat)",
    departments: [
      {
        id: "dept-rev-cert",
        name: "Certificates & Social Welfare",
        desks: [
          {
            id: "desk-1",
            name: "Desk 1 - Revenue Certificates",
            officerName: "Officer R. Sharma",
            officerDesignation: "Nayab Tehsildar",
            qrCode: "GOV-TEH-DESK-01",
            currentServingToken: "REV-102",
            status: "ACTIVE"
          }
        ],
        services: [
          { id: "srv-income", name: "Income Certificate", estMinutes: 10 },
          { id: "srv-caste", name: "Caste & Community Certificate", estMinutes: 12 },
          { id: "srv-domicile", name: "Domicile / Residence Certificate", estMinutes: 10 }
        ]
      },
      {
        id: "dept-rev-land",
        name: "Land Records & Mutation",
        desks: [
          {
            id: "desk-2",
            name: "Desk 2 - Land Mutation & Records",
            officerName: "Officer S. Patil",
            officerDesignation: "Revenue Inspector (RI)",
            qrCode: "GOV-TEH-DESK-02",
            currentServingToken: "REV-201",
            status: "ACTIVE"
          }
        ],
        services: [
          { id: "srv-mutation", name: "Property Mutation / 7-12 Extract", estMinutes: 15 },
          { id: "srv-land-map", name: "Certified Cadastral Map", estMinutes: 15 }
        ]
      }
    ]
  },
  {
    id: "rto",
    name: "Regional Transport Office (RTO)",
    code: "RTO",
    description: "Driving licenses, learner permits, vehicle registration, fitness certificates & transfers.",
    address: "Transport Nagar, Sector 4, Ring Road",
    operatingHours: "10:00 AM - 05:30 PM (Mon-Fri)",
    departments: [
      {
        id: "dept-rto-dl",
        name: "Driving License Branch",
        desks: [
          {
            id: "desk-3",
            name: "Desk 3 - Driving License & Renewals",
            officerName: "Officer M. Verma",
            officerDesignation: "Motor Vehicle Inspector",
            qrCode: "GOV-RTO-DESK-03",
            currentServingToken: "RTO-301",
            status: "ACTIVE"
          }
        ],
        services: [
          { id: "srv-dl-renew", name: "Driving License Renewal", estMinutes: 10 },
          { id: "srv-learner", name: "Learner's License Verification", estMinutes: 8 },
          { id: "srv-dl-intl", name: "International Driving Permit", estMinutes: 12 }
        ]
      },
      {
        id: "dept-rto-veh",
        name: "Vehicle Registration & Permits",
        desks: [
          {
            id: "desk-4",
            name: "Desk 4 - Vehicle RC & NOC",
            officerName: "Officer K. Rao",
            officerDesignation: "Assistant RTO",
            qrCode: "GOV-RTO-DESK-04",
            currentServingToken: "RTO-402",
            status: "ACTIVE"
          }
        ],
        services: [
          { id: "srv-rc-transfer", name: "Transfer of Vehicle Ownership (RC)", estMinutes: 15 },
          { id: "srv-rc-noc", name: "Vehicle NOC for Other State", estMinutes: 12 }
        ]
      }
    ]
  },
  {
    id: "municipal",
    name: "Municipal Corporation",
    code: "MUN",
    description: "Property tax, trade licenses, building plan approval, water supply & vital records.",
    address: "Nagar Nigam Bhavan, Central Square",
    operatingHours: "09:30 AM - 05:00 PM (Mon-Sat)",
    departments: [
      {
        id: "dept-mun-tax",
        name: "Property & Commercial Tax",
        desks: [
          {
            id: "desk-5",
            name: "Desk 5 - Property Tax Assessment",
            officerName: "Officer A. Gupta",
            officerDesignation: "Tax Revenue Collector",
            qrCode: "GOV-MUN-DESK-05",
            currentServingToken: "MUN-501",
            status: "ACTIVE"
          }
        ],
        services: [
          { id: "srv-prop-tax", name: "Property Tax Payment & Assessment", estMinutes: 10 },
          { id: "srv-trade-lic", name: "New Commercial Trade License", estMinutes: 15 }
        ]
      },
      {
        id: "dept-mun-civic",
        name: "Birth, Death & Public Health",
        desks: [
          {
            id: "desk-6",
            name: "Desk 6 - Vital Statistics & Health",
            officerName: "Officer P. Joshi",
            officerDesignation: "Health Officer & Registrar",
            qrCode: "GOV-MUN-DESK-06",
            currentServingToken: "MUN-602",
            status: "ACTIVE"
          }
        ],
        services: [
          { id: "srv-birth-cert", name: "Birth Certificate Registration", estMinutes: 8 },
          { id: "srv-death-cert", name: "Death Certificate Registration", estMinutes: 8 },
          { id: "srv-water-conn", name: "Municipal Water Connection", estMinutes: 12 }
        ]
      }
    ]
  }
];

// Sample seed appointments
const DEFAULT_APPOINTMENTS = [
  {
    bookingId: "APT-20260928-8921",
    citizenName: "Rahul Sen",
    phone: "9876543210",
    idNumber: "XXXX-XXXX-1234",
    officeId: "tehsildar",
    deptId: "dept-rev-cert",
    deskId: "desk-1",
    serviceName: "Income Certificate",
    date: "2026-09-28",
    timeSlot: "10:30 AM - 11:00 AM",
    status: "BOOKED",
    createdAt: "2026-09-28T09:00:00Z"
  },
  {
    bookingId: "APT-20260928-4423",
    citizenName: "Priya Nair",
    phone: "9823456789",
    idNumber: "XXXX-XXXX-5678",
    officeId: "rto",
    deptId: "dept-rto-dl",
    deskId: "desk-3",
    serviceName: "Driving License Renewal",
    date: "2026-09-28",
    timeSlot: "11:00 AM - 11:30 AM",
    status: "BOOKED",
    createdAt: "2026-09-28T09:15:00Z"
  }
];

// Sample initial live queue tokens
const DEFAULT_TOKENS = [
  {
    tokenId: "REV-101",
    deskId: "desk-1",
    deptId: "dept-rev-cert",
    officeId: "tehsildar",
    citizenName: "Amitabh Banerjee",
    serviceName: "Income Certificate",
    appointmentId: null,
    status: "COMPLETED",
    createdAt: "2026-09-28T09:40:00Z",
    calledAt: "2026-09-28T09:42:00Z",
    completedAt: "2026-09-28T09:55:00Z"
  },
  {
    tokenId: "REV-102",
    deskId: "desk-1",
    deptId: "dept-rev-cert",
    officeId: "tehsildar",
    citizenName: "Sunita Roy",
    serviceName: "Caste & Community Certificate",
    appointmentId: null,
    status: "SERVING",
    createdAt: "2026-09-28T09:50:00Z",
    calledAt: "2026-09-28T10:00:00Z"
  },
  {
    tokenId: "REV-103",
    deskId: "desk-1",
    deptId: "dept-rev-cert",
    officeId: "tehsildar",
    citizenName: "Vikas Deshmukh",
    serviceName: "Income Certificate",
    appointmentId: null,
    status: "WAITING",
    createdAt: "2026-09-28T10:05:00Z"
  },
  {
    tokenId: "REV-104",
    deskId: "desk-1",
    deptId: "dept-rev-cert",
    officeId: "tehsildar",
    citizenName: "Ananya Mehta",
    serviceName: "Domicile / Residence Certificate",
    appointmentId: null,
    status: "WAITING",
    createdAt: "2026-09-28T10:12:00Z"
  },
  {
    tokenId: "RTO-301",
    deskId: "desk-3",
    deptId: "dept-rto-dl",
    officeId: "rto",
    citizenName: "Karan Johar",
    serviceName: "Driving License Renewal",
    appointmentId: null,
    status: "SERVING",
    createdAt: "2026-09-28T10:00:00Z",
    calledAt: "2026-09-28T10:05:00Z"
  },
  {
    tokenId: "MUN-501",
    deskId: "desk-5",
    deptId: "dept-mun-tax",
    officeId: "municipal",
    citizenName: "Meenakshi Sundaram",
    serviceName: "Property Tax Payment & Assessment",
    appointmentId: null,
    status: "SERVING",
    createdAt: "2026-09-28T10:02:00Z",
    calledAt: "2026-09-28T10:10:00Z"
  }
];
