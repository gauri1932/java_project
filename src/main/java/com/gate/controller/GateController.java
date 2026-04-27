package com.gate.controller;

import com.gate.entity.AuthorizedPerson;
import com.gate.service.FaceDatabase;
import org.bytedeco.javacpp.DoublePointer;
import org.bytedeco.javacpp.indexer.UByteRawIndexer;
import org.bytedeco.opencv.global.opencv_imgproc;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Rect;
import org.bytedeco.opencv.opencv_core.RectVector;
import org.bytedeco.opencv.opencv_core.Size;
import org.bytedeco.opencv.opencv_objdetect.CascadeClassifier;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Orchestrates the application flow. Handles computer vision logic and delegates access logic.
 */
public class GateController {
    private FaceDatabase db;
    private CascadeClassifier faceDetector; //CascadeClassifier is a class from OpenCV that is used to detect objects in an image.and it is used to detect faces in an image.it is a pre-trained model that is trained on a large dataset of faces.
    private static final int ENCODING_SIZE = 30; // 30x30 image = 900 features
    private static final String LOG_FILE = "access_logs.txt";

    public GateController(FaceDatabase db) {
        this.db = db;
        // Load the haarcascade file
        File cascadeFile = new File("src/main/resources/haarcascade_frontalface_alt.xml");
        if (!cascadeFile.exists() || cascadeFile.length() == 0) {
            System.err.println("ERROR: haarcascade_frontalface_alt.xml not found or empty.");
            System.err.println("Make sure it's placed in src/main/resources/!");
        }
        this.faceDetector = new CascadeClassifier(cascadeFile.getAbsolutePath());
    }

    /**
     * Checks an incoming webcam frame for authorized faces.
     * @param frame The Mat containing current frame.
     * @return 1 if access granted, 2 if access denied, 0 if no face detected.
     */
    public int grantAccess(Mat frame, boolean isExit) {
        Mat grayFrame = new Mat();
        // Convert to grayscale for detection
        opencv_imgproc.cvtColor(frame, grayFrame, opencv_imgproc.COLOR_BGR2GRAY); 

        RectVector faces = new RectVector();
        // Detect faces (scaleFactor 1.1, minNeighbors 3)
        faceDetector.detectMultiScale(grayFrame, faces, 1.1, 3, 0, new Size(50, 50), new Size());

        long totalFaces = faces.size();
        if (totalFaces == 0) {
            return 0; // No face found
        }

        // Processing the first detected face only to keep it simple
        Rect faceBounds = faces.get(0);
        Mat croppedFace = new Mat(grayFrame, faceBounds);
        
        // Encode the face (simplified for beginers)
        double[] encoding = encodeFace(croppedFace);

        // Recognize using the database service
        AuthorizedPerson person = db.recognize(encoding);

        if (person != null) {
            String timeNowStr = java.time.LocalDateTime.now().toString();
            
            if (isExit) {
                if (!person.isInside()) {
                    String msg = "Exit Denied: " + person.getName() + " is already outside.";
                    System.out.println("\n*** " + msg + " ***\n");
                    logAccess(person.getName() + " (Exit Denied, Already outside)", false);
                    return 2;
                }

                java.time.LocalTime now = java.time.LocalTime.now();
                if (now.isBefore(java.time.LocalTime.of(6, 0)) || now.isAfter(java.time.LocalTime.of(20, 0))) {
                    String msg = "Exit Denied: " + person.getName() + ", outings are only allowed between 06:00 and 20:00. Current time: " + now;
                    System.out.println("\n*** " + msg + " ***\n");
                    logAccess(person.getName() + " (Exit Denied, Out of permitted hours)", false);
                    return 2;
                }
                person.setLastOutTime(timeNowStr);
                person.setInside(false);
            } else {
                if (person.isInside()) {
                    String msg = "Entry Denied: " + person.getName() + " is already inside.";
                    System.out.println("\n*** " + msg + " ***\n");
                    logAccess(person.getName() + " (Entry Denied, Already inside)", false);
                    return 2;
                }
                person.setLastInTime(timeNowStr);
                person.setInside(true);
            }

            db.saveDatabase();

            String action = isExit ? "Exit Granted" : "Entry Granted";
            String msg = action + ": " + person.getName() + " [Level: " + person.getAccessLevel() + ", MIS: " + person.getMisNumber() + ", Contact: " + person.getContactInfo() + "]";
            System.out.println("\n*** " + msg + " ***\n");
            logAccess(person.getName() + " (" + action + ")", true);
            // Optionally draw a green rectangle on the frame here
            return 1;
        }

        System.out.println("Access Denied: Unrecognized person.");
        logAccess("Unknown", false);
        return 2;
    }

    /**
     * Extracts a face encoding so it can be added to the database by the Admin.
     * @param frame Webcam frame.
     * @return double[] face encoding, or null if no face found.
     */
    public double[] extractFaceEncoding(Mat frame) {
        Mat grayFrame = new Mat();
        opencv_imgproc.cvtColor(frame, grayFrame, opencv_imgproc.COLOR_BGR2GRAY);

        RectVector faces = new RectVector();
        faceDetector.detectMultiScale(grayFrame, faces, 1.1, 3, 0, new Size(50, 50), new Size());

        if (faces.size() == 0) return null;

        Rect faceBounds = faces.get(0);
        Mat croppedFace = new Mat(grayFrame, faceBounds);
        return encodeFace(croppedFace);
    }

    /**
     * Simplistic encoding mechanism: resizes the face to 30x30 pixels and flattens it.
     * This avoids needing complex ML model training for a beginner college project.
     */
    private double[] encodeFace(Mat faceMat) {
        Mat resized = new Mat();
        opencv_imgproc.resize(faceMat, resized, new Size(ENCODING_SIZE, ENCODING_SIZE));
        
        // Flatten grayscale matrix into 1D array of length 900
        double[] features = new double[ENCODING_SIZE * ENCODING_SIZE];
        UByteRawIndexer indexer = resized.createIndexer();
        
        int idx = 0;
        for (int y = 0; y < ENCODING_SIZE; y++) {
            for (int x = 0; x < ENCODING_SIZE; x++) {
                // Get pixel value (0-255) and normalize it to (0.0-1.0)
                features[idx++] = indexer.get(y, x) / 255.0;
            }
        }
        indexer.release();
        return features;
    }

    /**
     * Writes log to the console and a file.
     */
    private void logAccess(String name, boolean granted) {
        String logEntry = LocalDateTime.now() + " - Name: " + name + " - Access Granted: " + granted + "\n";
        try (FileWriter fw = new FileWriter(LOG_FILE, true)) {
            fw.write(logEntry);
        } catch (IOException e) {
            System.err.println("Failed to write to log file.");
        }
    }
}
