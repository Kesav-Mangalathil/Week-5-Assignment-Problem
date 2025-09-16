import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

final class MedicalRecord {
    private final String recordId;
    private final String patientDNA;
    private final String[] allergies;
    private final String[] medicalHistory;
    private final LocalDate birthDate;
    private final String bloodType;

    public MedicalRecord(String patientDNA, String[] allergies, String[] history,
                         LocalDate birthDate, String bloodType) {
        if (patientDNA == null || birthDate == null || bloodType == null || bloodType.isEmpty()) {
            throw new IllegalArgumentException("Invalid medical data");
        }
        this.recordId = UUID.randomUUID().toString();
        this.patientDNA = patientDNA;
        this.allergies = Arrays.copyOf(allergies, allergies.length);
        this.medicalHistory = Arrays.copyOf(history, history.length);
        this.birthDate = birthDate;
        this.bloodType = bloodType;
    }

    public String getRecordId() { return recordId; }
    public String getPatientDNA() { return patientDNA; }
    public String[] getAllergies() { return Arrays.copyOf(allergies, allergies.length); }
    public String[] getMedicalHistory() { return Arrays.copyOf(medicalHistory, medicalHistory.length); }
    public LocalDate getBirthDate() { return birthDate; }
    public String getBloodType() { return bloodType; }

    public final boolean isAllergicTo(String substance) {
        for (String allergy : allergies) {
            if (allergy.equalsIgnoreCase(substance)) return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return "MedicalRecord{bloodType=" + bloodType + ", birthDate=" + birthDate + "}";
    }
}

class Patient {
    private final String patientId;
    private final MedicalRecord medicalRecord;
    private String currentName;
    private String emergencyContact;
    private String insuranceInfo;
    private int roomNumber;
    private String attendingPhysician;

    public Patient(String name, MedicalRecord record) {
        this(name, record, "Unknown", "None", 0, "Unassigned");
    }

    public Patient(String name, MedicalRecord record, String contact,
                   String insurance, int room, String physician) {
        if (record == null || name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Invalid patient data");
        }
        this.patientId = UUID.randomUUID().toString();
        this.medicalRecord = record;
        this.currentName = name;
        this.emergencyContact = contact;
        this.insuranceInfo = insurance;
        this.roomNumber = room;
        this.attendingPhysician = physician;
    }

    String getBasicInfo() { // Package-private
        return "PatientID: " + patientId + ", Name: " + currentName +
                ", Room: " + roomNumber + ", Physician: " + attendingPhysician;
    }

    public String getPublicInfo() {
        return "Patient: " + currentName + " | Room: " + roomNumber;
    }

    public void setRoomNumber(int room) { this.roomNumber = room; }
    public void setAttendingPhysician(String physician) { this.attendingPhysician = physician; }
    public void setEmergencyContact(String contact) { this.emergencyContact = contact; }

    @Override
    public String toString() {
        return "Patient[name=" + currentName + ", room=" + roomNumber + "]";
    }
}

class Doctor {
    private final String licenseNumber;
    private final String specialty;
    private final Set<String> certifications;

    public Doctor(String licenseNumber, String specialty, String[] certs) {
        this.licenseNumber = licenseNumber;
        this.specialty = specialty;
        this.certifications = new HashSet<>(Arrays.asList(certs));
    }

    public String getSpecialty() { return specialty; }

    @Override
    public String toString() {
        return "Doctor[" + specialty + ", license=" + licenseNumber + "]";
    }
}

class Nurse {
    private final String nurseId;
    private final String shift;
    private final String[] qualifications;

    public Nurse(String nurseId, String shift, String[] qualifications) {
        this.nurseId = nurseId;
        this.shift = shift;
        this.qualifications = Arrays.copyOf(qualifications, qualifications.length);
    }

    @Override
    public String toString() {
        return "Nurse[" + nurseId + ", shift=" + shift + "]";
    }
}

class Administrator {
    private final String adminId;
    private final String[] accessPermissions;

    public Administrator(String adminId, String[] permissions) {
        this.adminId = adminId;
        this.accessPermissions = Arrays.copyOf(permissions, permissions.length);
    }

    @Override
    public String toString() {
        return "Admin[" + adminId + "]";
    }
}

class HospitalSystem {
    private final Object[] patientRegistry;
    public static final String PRIVACY_POLICY = "HIPAA-COMPLIANT";

    public HospitalSystem(Object[] registry) {
        this.patientRegistry = registry;
    }

    public boolean admitPatient(Object patient, Object staff) {
        if (patient instanceof Patient && validateStaffAccess(staff, patient)) {
            System.out.println("Patient admitted: " + ((Patient) patient).getPublicInfo());
            return true;
        }
        System.out.println("Access Denied. Cannot admit patient.");
        return false;
    }

    private boolean validateStaffAccess(Object staff, Object patient) {
        if (staff instanceof Doctor) return true;
        if (staff instanceof Nurse) return true;
        if (staff instanceof Administrator) return true;
        return false;
    }

    void printRegistry() {
        for (Object p : patientRegistry) {
            if (p instanceof Patient) {
                System.out.println(((Patient) p).getBasicInfo());
            }
        }
    }
}

public class HospitalSystem_Main {
    public static void main(String[] args) {
        MedicalRecord record1 = new MedicalRecord("DNA123",
                new String[]{"Peanuts"}, new String[]{"Asthma"},
                LocalDate.of(1995, 5, 10), "O+");

        Patient patient1 = new Patient("Alice", record1, "Bob", "InsuranceX", 101, "Dr. Smith");
        Patient patient2 = new Patient("John", record1);

        Doctor doctor = new Doctor("LIC123", "Cardiology", new String[]{"BLS", "ACLS"});
        Nurse nurse = new Nurse("N001", "Night", new String[]{"Certified"});
        Administrator admin = new Administrator("A001", new String[]{"FULL_ACCESS"});

        Object[] registry = {patient1, patient2};
        HospitalSystem system = new HospitalSystem(registry);

        system.admitPatient(patient1, doctor);
        system.admitPatient(patient2, nurse);
        system.printRegistry();

        System.out.println("Is Alice allergic to Peanuts? " + record1.isAllergicTo("Peanuts"));
        System.out.println("Doctor Info: " + doctor);
        System.out.println("Patient Public Info: " + patient1.getPublicInfo());
    }
}
