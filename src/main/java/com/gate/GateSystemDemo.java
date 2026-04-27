package com.gate;

import com.gate.entity.AuthorizedPerson;
import com.gate.controller.GateController;
import com.gate.service.FaceDatabase;
import org.bytedeco.opencv.global.opencv_highgui;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_videoio.VideoCapture;

import java.awt.Toolkit;
import java.util.Scanner;
import java.util.UUID;

/**
 * Main application demo. Handles UI and console menu.
 */
public class GateSystemDemo {

    private static FaceDatabase database;
    private static GateController controller;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("  Automated Gate Entry/Exit System");
        System.out.println("=========================================");

        // Initialize Services and Controllers
        database = new FaceDatabase("database.json");
        controller = new GateController(database);

        boolean running = true;
        while (running) {
            System.out.println("\nOptions:");
            System.out.println("1. Admin: Add new authorized person via Webcam");
            System.out.println("2. Live System Demonstration (Gate Entry Simulation)");
            System.out.println("3. Live System Demonstration (Gate Exit Simulation)");
            System.out.println("4. Admin: View Personnel Currently in Campus");
            System.out.println("5. Exit System");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    addPersonViaWebcam();
                    break;
                case "2":
                    runLiveDemo(false);
                    break;
                case "3":
                    runLiveDemo(true);
                    break;
                case "4":
                    viewCampusStatus();
                    break;
                case "5":
                    System.out.println("Shutting down the system. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid selection. Try again.");
            }
        }
    }

    private static void addPersonViaWebcam() {
        System.out.print("Enter name for the new Admin/User: ");
        String name = scanner.nextLine();

        System.out.print("Enter access level (e.g., Student): ");
        String accessLevel = scanner.nextLine();

        System.out.print("Enter MIS number (e.g., 112103...): ");
        String misNumber = scanner.nextLine();

        System.out.print("Enter Contact Info (e.g., Email or Phone number): ");
        String contactInfo = scanner.nextLine();

        System.out.println("Starting webcam. Please look at the camera. Press 'c' to capture your face, or 'q' to quit.");

        VideoCapture camera = new VideoCapture(0);
        if (!camera.isOpened()) {
            System.err.println("Error: Cannot open camera.");
            return;
        }

        Mat frame = new Mat();
        double[] capturedEncoding = null;

        while (true) {
            if (camera.read(frame)) {
                opencv_highgui.imshow("Admin - Capture Face", frame);
                
                int key = opencv_highgui.waitKey(30);
                if (key == 'q' || key == 'Q') {
                    System.out.println("Capture cancelled.");
                    break;
                } else if (key == 'c' || key == 'C') {
                    // Try to extract face encoding
                    capturedEncoding = controller.extractFaceEncoding(frame);
                    if (capturedEncoding != null) {
                        System.out.println("Face captured successfully!");
                        break;
                    } else {
                        System.out.println("No face detected in frame. Try looking directly into the camera and press 'C' again.");
                    }
                }
            }
        }

        camera.release();
        opencv_highgui.destroyAllWindows();

        if (capturedEncoding != null) {
            String id = UUID.randomUUID().toString();
            AuthorizedPerson newPerson = new AuthorizedPerson(id, name, capturedEncoding, accessLevel, misNumber, contactInfo);
            database.addPerson(newPerson);
            System.out.println("Successfully added " + name + " to the Face Database!");
        }
    }

    private static void runLiveDemo(boolean isExit) {
        System.out.println("Starting Live Gate Simulation (" + (isExit ? "EXIT MODE" : "ENTRY MODE") + ")...");
        System.out.println("Please show your face to the camera. Press 'q' to stop simulation.");


        VideoCapture camera = new VideoCapture(0);
        if (!camera.isOpened()) {
            System.err.println("Error: Cannot connect to webcam (VideoCapture 0). Check hardware.");
            return;
        }


        //Mat is a class from OpenCV that represents an image or matrix of pixel data.
        Mat frame = new Mat();
        // Delay to prevent spamming access logs every single 30ms frame
        long lastAccessGrantedTime = 0;

        while (true) {
            if (camera.read(frame)) { //camera is class from opencv that represents a video capture device
                opencv_highgui.imshow("Live Gate Entry System", frame); //opencv_highgui.imshow is a class from OpenCV that displays an image or video frame in a window.and this is necessary for the display of the video frame
                
                long currentTime = System.currentTimeMillis();
                // Only process once every 8 seconds to simulate a gate check interval and prevent beep spam
                if (currentTime - lastAccessGrantedTime > 8000) {
                    int accessStatus = controller.grantAccess(frame, isExit);
                    if (accessStatus != 0) { // If a face was processed
                        lastAccessGrantedTime = currentTime; // Prevent spamming console for the next 8 seconds
                        if (accessStatus == 1) { // If access was granted
                            System.out.println(">>> Gate OPENING! <<<");
                            Toolkit.getDefaultToolkit().beep(); // Distinct audio feedback
                        }
                    }
                }

                // Wait 30ms and check for quit signal
                int key = opencv_highgui.waitKey(30);
                if (key == 'q' || key == 'Q' || key == 27 /* Esc key */) {
                    System.out.println("Closing Live Demo.");
                    break;
                }
            } else {
                System.err.println("Error reading frame from webcam.");
                break;
            }
        }

        camera.release();
        opencv_highgui.destroyAllWindows();
    }

    private static void viewCampusStatus() {
        System.out.println("\n--- Personnel Currently in Campus ---");
        boolean found = false;
        for (AuthorizedPerson p : database.getAllPersons()) {
            if (p.isInside()) {
                System.out.println("- " + p.getName() + " [MIS: " + p.getMisNumber() + "] | Entered at: " + p.getLastInTime());
                found = true;
            }
        }
        if (!found) {
            System.out.println("No personnel currently inside.");
        }
        System.out.println("-------------------------------------\n");
    }
}
