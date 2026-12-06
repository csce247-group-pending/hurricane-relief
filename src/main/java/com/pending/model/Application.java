package com.pending.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.pending.location.MapTools;
import com.pending.model.data.Database;
import com.pending.model.data.serializables.Contact;
import com.pending.model.data.serializables.LivingBeing;
import com.pending.model.data.serializables.Location;
import com.pending.model.data.serializables.ReliefRequest;
import com.pending.model.data.serializables.Shelter;
import com.pending.model.data.serializables.ShelterManager;
import com.pending.model.data.serializables.User;
import com.pending.model.data.serializables.Volunteer;
import com.pending.model.enums.ContactPreference;
import com.pending.model.enums.LivingBeingType;
import com.pending.model.enums.ReliefStatus;
import com.pending.model.enums.ReliefType;

/**
 * Controls application actions and stores the currently logged-in user.
 * This class uses the Database class to load and manage project data.
 */
public class Application {
    private static Application application;

    private Database database;

    // Session Variables
    private User currentUser;
    private Location location;
    private Shelter currShelter;
    private ArrayList<LivingBeing> pendingGroupMembers;
    private ArrayList<Shelter> sortedSheltersCache;

    /**
     * Creates the application and loads saved database information.
     */
    private Application() {
        database = Database.getInstance();
        database.read();
        currentUser = null;
        location = null;
        currShelter = null;
        pendingGroupMembers = null;
        sortedSheltersCache = null;
    }

    /**
     * Gets the single Application instance.
     *
     * @return the Application instance
     */
    public static Application getInstance() {
        if (application == null) {
            application = new Application();
        }

        return application;
    }

    /**
     * Creates a new user account using text-based location, date, and
     * contact data.
     *
     * @param firstName the user's first name
     * @param lastName the user's last name
     * @param dateOfBirth the user's date of birth in YYYY-MM-DD format
     * @param password the user's password
     * @param address the user's comma-separated address
     * @param userContactEmail the user's email address
     * @param userContactPhone the user's phone number
     * @param userContactPreference the user's preferred contact method
     * @param emergencyContactEmail the emergency contact email address
     * @param emergencyContactPhone the emergency contact phone number
     * @param emergencyContactPreference the emergency contact preference
     * @return true if the account was created; otherwise false
     */
    public boolean requestCreateAccount(String firstName, String lastName,
            String dateOfBirth, String password, String address,
            String userContactEmail, String userContactPhone,
            String userContactPreference, String emergencyContactEmail,
            String emergencyContactPhone,
            String emergencyContactPreference) {

        String[] locationInformation = address.split(", ");
        String state = locationInformation[2];
        String city = locationInformation[1];
        String street = locationInformation[0];
        String zip = locationInformation[3];

        Location location = new Location(state, city, street, zip);

        Contact userContact = new Contact(userContactEmail,
                userContactPhone,
                ContactPreference.valueOf(userContactPreference));

        Contact emergencyContact = new Contact(emergencyContactEmail,
                emergencyContactPhone,
                ContactPreference.valueOf(emergencyContactPreference));

        return database.createAccount(firstName, lastName,
                LocalDate.parse(dateOfBirth), new ArrayList<>(), password,
                location, userContact, emergencyContact);
    }

    /**
     * Attempts to log in a user with an email address and password.
     *
     * @param email the user's email address
     * @param password the user's password
     * @return the logged-in user's profile string if login succeeds;
     *         otherwise null
     */
    public String attemptLogin(String email, String password) {
        currentUser = database.attemptLogin(email, password);

        if (currentUser == null) {
            return null;
        }

        updateSessionLocation(currentUser.getLocation());

        if (currentUser instanceof ShelterManager shelterManager) {
            setShelter(shelterManager.getShelter());
        }

        return getUserString();
    }

        /**
     * Gets the user currently logged in to the application.
     *
     * @return the current user, or null when no user is logged in
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Gets the current user's formatted profile information.
     *
     * @return the current user's profile string, or null if no user is logged in
     */
    public String getUserString() {
        if (currentUser == null) {
            return null;
        }

        return currentUser.toString();
    }

    /**
     * Gets a formatted volunteer profile for the current user.
     *
     * @return the volunteer profile, a role message, or null if logged out
     */
    public String getVolunteerProfile() {
        if (currentUser == null) {
            return null;
        }

        if (currentUser instanceof Volunteer volunteer) {
            return volunteer.toString();
        } else {
            return "Not a volunteer";
        }
    }

    /**
     * Logs out the current user and clears session information.
     */
    public void logout() {
        currentUser = null;
        location = null;
        currShelter = null;
        pendingGroupMembers = null;
        sortedSheltersCache = null;
    }

    /**
     * Gets the logged-in user's full name.
     *
     * @return the user's first and last name
     */
    public String getUserFullName() {
        return currentUser.getFirstName() + " "
                + currentUser.getLastName();
    }

    /**
     * Creates a relief request for the current user.
     *
     * @param description the request description
     * @return true if the request was created; otherwise false
     */
    public boolean createReliefRequest(String description) {
        return database.createReliefRequest(currentUser, description,
                currentUser.getLocation(),
                new ArrayList<>(List.of(currentUser)),
                currentUser.getUserContact());
    }

    /**
     * Opens a relief request when the current user is a volunteer.
     *
     * @param reliefRequest the request to open
     * @return true if the request was opened; otherwise false
     */
    public boolean openReliefRequest(ReliefRequest reliefRequest) {
        if (currentUser instanceof Volunteer volunteer 
            && volunteer.openReliefRequest(reliefRequest)) {
            
            database.write(Volunteer.class);
            return true;
        }

        return false;
    }

    /**
     * Opens a relief request by its 0-based index in the current user's
     * request list.
     *
     * @param index the 0-based index of the request to open
     * @return true if the request was opened; otherwise false
     */
    public boolean openReliefRequest(int index) {
        if (currentUser == null) {
            return false;
        }

        if (currentUser instanceof Volunteer volunteer) {
            ArrayList<ReliefRequest> requests =
                    database.getSortedReliefRequests(volunteer.getSorter());

            if (requests == null || index < 0 || index >= requests.size()) {
                return false;
            }

            return openReliefRequest(requests.get(index));
        }

        return false;
    }

    /**
     * Assigns the currently opened relief request to the logged-in volunteer.
     *
     * @return true if the volunteer accepted the request; otherwise false
     */
    public boolean acceptCurrentReliefRequest() {
        ReliefRequest currTask = getCurrentReliefRequest();

        if (currTask == null) {
            return false;
        }

        return acceptReliefRequest(currTask);
    }

    /**
     * Assigns a relief request by its 0-based index to the logged-in volunteer.
     *
     * @param index the 0-based index of the request to accept
     * @return true if the volunteer accepted the request; otherwise false
     */
    public boolean acceptReliefRequest(int index) {
        ArrayList<ReliefRequest> requests = getReliefRequests();

        if (requests == null || index < 0 || index >= requests.size()) {
            return false;
        }

        return acceptReliefRequest(requests.get(index));
    }

    /**
     * Assigns a relief request to the logged-in volunteer.
     *
     * @param reliefRequest the request to accept
     * @return true if the volunteer accepted the request; otherwise false
     */
    private boolean acceptReliefRequest(ReliefRequest reliefRequest) {
        if (currentUser instanceof Volunteer volunteer
                && volunteer.acceptReliefRequest(reliefRequest)) {

            database.write(ReliefRequest.class);
            database.write(Volunteer.class);
            return true;
        }

        return false;
    }

    public boolean closeReliefRequest(ReliefRequest reliefRequest) {
        if (!(currentUser instanceof ShelterManager shelterManager)) {
            System.out.println("Only Shelter Managers can complete tasks.");
            return false;
        }

        if (reliefRequest == null || reliefRequest.getAssignedTo() == null) {
            System.out.println("No assigned relief request to complete.");
            return false;
        }

        boolean completed = shelterManager.closeReliefRequest(reliefRequest);

        if (completed) {
            database.write(ReliefRequest.class);
            database.write(Volunteer.class);
        }

        return completed;
    }

    /**
     * Completes the current shelter manager's assigned request.
     *
     * @return true if the request was completed; otherwise false
     */
    public boolean closeReliefRequest() {
        if (!(currentUser instanceof ShelterManager shelterManager)) {
            System.out.println("Only Shelter Managers can complete tasks.");
            return false;
        }

        if (shelterManager.getTask() == null) {
            System.out.println("No relief request is assigned to this manager.");
            return false;
        }

        boolean completed = shelterManager.closeReliefRequest(
                shelterManager.getTask());

        if (completed) {
            database.write(ReliefRequest.class);
            database.write(Volunteer.class);
        }

        return completed;
    }

    /**
     * Cancels a relief request..
     *
     * @return true if the request was canceled; otherwise false
     */
    public boolean cancelReliefRequest(ReliefRequest reliefRequest) {
        if (reliefRequest.getAssignedTo() != null) {
            reliefRequest.getAssignedTo().setTask(null);
            reliefRequest.setAssignedTo(null);
            database.write(Volunteer.class);
        }

        reliefRequest.setStatus(ReliefStatus.CANCELED);
        database.write(ReliefRequest.class);

        return true;
    }

    /**
     * Gets all shelters as display text.
     *
     * @return a list of shelter descriptions
     */
    public ArrayList<String> getShelters() {
        ArrayList<String> shelterStrings = new ArrayList<>();

        for (Shelter shelter : database.getShelters()) {
            shelterStrings.add(shelter.toString());
        }

        return shelterStrings;
    }

    public ArrayList<Shelter> getShelterObjects() {
        return database.getShelters();
    }

    /**
     * Gets all relief requests as display text.
     *
     * @return a list of request descriptions
     */
    public ArrayList<String> getRequests() {
        ArrayList<String> requestStrings = new ArrayList<>();

        for (ReliefRequest request : database.getRequests()) {
            requestStrings.add(request.toString());
        }

        return requestStrings;
    }

    /**
     * Gets hurricane data for display.
     *
     * @return hurricane data, when implemented
     */
    public ArrayList<String> getHurricaneData() {
        return null;
    }

    /**
     * Gets all contacts as display text.
     *
     * @return a list of contact descriptions
     */
    public ArrayList<String> getContacts() {
        ArrayList<String> contactStrings = new ArrayList<>();

        for (Contact contact : database.getContacts()) {
            contactStrings.add(contact.toString());
        }

        return contactStrings;
    }

    /**
     * Gets the logged-in user's current location.
     *
     * @return the location as text
     */
    public String getLocation() {
        return location.toString();
    }

    /**
     * Updates the location stored for the current user session.
     *
     * @param location the new session location
     */
    private void updateSessionLocation(Location location) {
        this.location = location;
    }

    /**
     * Gets driving times from the current user location to each shelter.
     *
     * @return shelter driving times, or null if unavailable
     */
    public ArrayList<Double> getShelterTimes() {
        if (location == null) {
            System.out.println("[Error] There is no current location");
            return null;
        }

        ArrayList<Shelter> shelters = database.getShelters();
        ArrayList<Double> shelterTimes = new ArrayList<>();

        try {
            for (Shelter shelter : shelters) {
                shelterTimes.add(MapTools.getInstance().getDrivingTime(
                        location, shelter.getLocation()));
            }
        } catch (Exception e) {
            System.out.println("There was a problem finding time to shelter.");
            e.printStackTrace();
        }

        return shelterTimes;
    }

    /**
     * Checks the current shelter manager's assigned group into their shelter.
     *
     * @return true if check-in succeeds; otherwise false
     */
    public boolean checkIntoShelter() {
        if (currentUser == null) {
            return false;
        }

        if (currentUser instanceof ShelterManager shelterManager) {
            ReliefRequest task = shelterManager.getTask();

            if (task == null) {
                return false;
            }

            boolean success = shelterManager.getShelter().checkIn(
                    task.getLivingBeings());

            if (success) {
                database.write(Shelter.class);
                return true;
            }
        }

        return false;
    }

    /**
     * Gets relief requests, sorted for volunteers when appropriate.
     *
     * @return relief requests available to the current user
     */
    public ArrayList<ReliefRequest> getReliefRequests() {
        if (currentUser instanceof Volunteer volunteer) {
            return database.getSortedReliefRequests(volunteer.getSorter());
        }

        return currentUser.getUserReliefRequests();
    }

    /**
     * Gets detailed text for the current volunteer's assigned request.
     *
     * @return the current request details or an appropriate status message
     */
    public String getCurrentReliefRequestString() {
        if (currentUser == null) {
            return "No Current User";
        }

        if (currentUser instanceof Volunteer volunteer) {
            ReliefRequest currTask = volunteer.getTask();

            if (currTask == null) {
                return "No Current Task";
            }

            return currTask.toStringDetailed();
        }

        return "User is not a Volunteer";
    }

    /**
     * Gets the relief request assigned to the current volunteer.
     *
     * @return the assigned request, or null when unavailable
     */
    private ReliefRequest getCurrentReliefRequest() {
        if (currentUser == null) {
            return null;
        }

        if (currentUser instanceof Volunteer volunteer) {
            return volunteer.getTask();
        }

        return null;
    }

    /**
     * Gets relief requests as formatted text strings, sorted for volunteers
     * when appropriate.
     *
     * @return a list of relief request descriptions available to the current user
     */
    public ArrayList<String> getReliefRequestStrings() {
        ArrayList<ReliefRequest> requests = getReliefRequests();
        ArrayList<String> requestStrings = new ArrayList<>();

        if (requests != null) {
            for (ReliefRequest request : requests) {
                requestStrings.add(request.toString());
            }
        }

        return requestStrings;
    }

    /**
     * Gets shelters sorted for the current volunteer's assigned request
     *
     * @return sorted shelters, or null when unavailable
     */
    private ArrayList<Shelter> getSortedShelters() {
        if (!(currentUser instanceof Volunteer volunteer)) {
            System.out.println("Only volunteers can view sorted shelters.");
            return null;
        }

        if (volunteer.getTask() == null) {
            System.out.println("No current task is assigned.");
            return null;
        }

        if(sortedSheltersCache == null) {
            return sortedSheltersCache = database.getSortedShelters(volunteer.getTask());
        } else {
            return sortedSheltersCache;
        }

    }

    /**
     * Gets sorted shelters as display strings for the current volunteer.
     *
     * @return sorted shelter descriptions, or null when unavailable
     */
    public ArrayList<String> getSortedShelterStrings() {
        ArrayList<Shelter> shelters = getSortedShelters();

        if (shelters == null) {
            return null;
        }

        ArrayList<String> shelterStrings = new ArrayList<>();

        for (Shelter shelter : shelters) {
            shelterStrings.add(shelter.toString());
        }

        return shelterStrings;
    }

    /**
     * Selects a shelter by its 0-based index in the sorted shelter list.
     *
     * @param index the 0-based index of the shelter
     * @return true if the shelter was selected; otherwise false
     */
    public boolean selectShelter(int index) {
        ArrayList<Shelter> shelters = getSortedShelters();

        if (shelters == null || index < 0 || index >= shelters.size()) {
            return false;
        }

        setShelter(shelters.get(index));
        // free up memory
        sortedSheltersCache = null;
        return currShelter != null;
    }

    /**
     * Gets the shelter selected for the current trip as display text.
     *
     * @return the selected shelter description
     */
    public String getShelter() {
        if (currShelter == null) {
            return "No current shelter selected";
        }

        if (currentUser instanceof ShelterManager) {
            return "Here is your shelter:\n" + currShelter.managerToString();
        }

        return currShelter.toString();
    }

    /**
     * Sets the shelter selected for the current trip.
     *
     * @param shelter the selected shelter
     */
    private void setShelter(Shelter shelter) {
        currShelter = shelter;
    }

    /**
     * Exports trip information for the current volunteer and selected shelter.
     *
     * @return true if the export succeeds; otherwise false
     */
    public boolean exportTripInformation() {
        if (currentUser == null || currShelter == null) {
            System.out.println("[Error] Not logged in or no shelter selected");
            return false;
        }

        if (currentUser instanceof Volunteer volunteer) {
            return database.exportTripInformation(volunteer, currShelter);
        }

        System.out.println("Only volunteers can export trip information.");
        return false;
    }

    /**
     * Sets relief needs for the currently logged-in user using enum names.
     *
     * @param reliefNeeds the requested relief-type names
     * @return true if the needs were updated; otherwise false
     */
    public boolean setCurrentUserReliefNeeds(
            ArrayList<String> reliefNeeds) {

        if (currentUser == null) {
            return false;
        }

        ArrayList<ReliefType> parsedNeeds = new ArrayList<>();

        for (String need : reliefNeeds) {
            parsedNeeds.add(ReliefType.valueOf(need));
        }

        currentUser.setReliefNeeds(parsedNeeds);
        return true;
    }

    /**
     * Starts a new family or group for a relief request.
     * The current user is automatically included when logged in.
     */
    public void startNewReliefGroup() {
        pendingGroupMembers = new ArrayList<>();

        if (currentUser != null) {
            pendingGroupMembers.add(currentUser);
        }
    }

    /**
     * Creates a living being from text values and adds it to the pending
     * relief-request group.
     *
     * @param firstName the member's first name
     * @param lastName the member's last name
     * @param dateOfBirth the member's date of birth in YYYY-MM-DD format
     * @param type the living-being type name
     * @param reliefNeeds the member's relief-type names
     */
    public void addMemberToReliefGroup(String firstName, String lastName,
            String dateOfBirth, String type,
            ArrayList<String> reliefNeeds) {

        ArrayList<ReliefType> parsedNeeds = new ArrayList<>();

        for (String need : reliefNeeds) {
            parsedNeeds.add(ReliefType.valueOf(need));
        }

        LivingBeing member = new LivingBeing(
                firstName,
                lastName,
                LocalDate.parse(dateOfBirth),
                LivingBeingType.valueOf(type),
                parsedNeeds
        );

        addMemberToReliefGroup(member);
    }

    /**
     * Adds a living being to pending relief group.
     *
     * @param livingBeing the living being to add
     */
    public void addMemberToReliefGroup(LivingBeing livingBeing) {
        pendingGroupMembers.add(livingBeing);
    }

    /**
     * Submits a relief request using the staged family or group members.
     *
     * @param description a description of the needed assistance
     * @return true if the request was submitted; otherwise false
     */
    public boolean submitGroupReliefRequest(String description) {
        if (currentUser == null) {
            return false;
        }

        if (pendingGroupMembers.isEmpty()) {
            pendingGroupMembers.add(currentUser);
        }
        System.out.println(pendingGroupMembers);

        boolean success = database.createReliefRequest(
                currentUser,
                description,
                currentUser.getLocation(),
                pendingGroupMembers,
                currentUser.getUserContact()
        );

        pendingGroupMembers = new ArrayList<>();
        return success;
    }

    /**
     * Submits a relief request using the staged family or group members.
     *
     * @param description a description of the needed assistance
     * @return true if the request was submitted; otherwise false
     */
    public boolean submitGroupReliefRequest(String description, Location location, Contact contact) {
        if (currentUser == null) {
            return false;
        }

        if (pendingGroupMembers.isEmpty()) {
            pendingGroupMembers.add(currentUser);
        }

        boolean success = database.createReliefRequest(
                currentUser,
                description,
                location,
                new ArrayList<>(pendingGroupMembers),
                contact
        );

        pendingGroupMembers.clear();
        return success;
    }

    public Location getUserLocation() {
        if (currentUser == null) {
            return null;
        }
        return location;
    }

    public ArrayList<Location> getShelterLocations() {
        ArrayList<Location> locations = new ArrayList<>();
        for (Shelter shelter: database.getShelters()) {
            locations.add(shelter.getLocation());   
        }
        return locations;
    }

    public boolean isVolunteer() {
        return currentUser != null && currentUser instanceof Volunteer;
    }

    public boolean updateCurrentUserLocation(String street, String city,
            String state, String zip) {
        if (currentUser == null
                || street == null || street.isBlank()
                || city == null || city.isBlank()
                || state == null || state.isBlank()
                || zip == null || zip.isBlank()) {
            return false;
        }

        Location newLocation = new Location(
                state.strip(),
                city.strip(),
                street.strip(),
                zip.strip()
        );

        if (!database.updateUserLocation(currentUser, newLocation)) {
            return false;
        }

        updateSessionLocation(newLocation);
        sortedSheltersCache = null;
        return true;
    }
}