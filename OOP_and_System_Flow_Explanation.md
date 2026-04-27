# Automated Gate Entry/Exit System: Architecture & Flow

This document provides a breakdown of how the Automated Gate Entry/Exit System works, focusing on its Object-Oriented design, class dependencies, and a detailed execution path for a demo simulation.

## 1. Integration of Object-Oriented Programming (OOP) Concepts

The project utilizes the four main pillars of OOP to create a robust and maintainable structure:

*   **Encapsulation:** 
    *   **Where it's used:** Classes like `FaceEntity` and `AuthorizedPerson` group related fields (like `id`, `name`, `faceEncoding`, `accessLevel`) and tightly control access to them using `private` variables and public `get` and `set` methods.
    *   **Why it matters:** This prevents outside classes from modifying the internal state directly, ensuring data integrity (e.g., stopping someone from arbitrarily changing an ID string without going through the setter).

*   **Abstraction:** 
    *   **Where it's used:**
        1.  `FaceEntity` is marked as an `abstract class`. You cannot instantiate a "generic face entity" because it doesn't represent a complete concept by itself.
        2.  `FaceRecognizer` is an `interface` that defines a `recognize(double[] query)` method. 
    *   **Why it matters:** `GateController` can rely on the concept of a `FaceRecognizer` without needing to know exactly how the math works, abstracting away complex facial matching algorithms.

*   **Inheritance:** 
    *   **Where it's used:** `public class AuthorizedPerson extends FaceEntity`.
    *   **Why it matters:** The `AuthorizedPerson` class automatically inherits `id`, `name`, and `faceEncoding` behaviors from `FaceEntity` so you don't have to rewrite them. It then specializes the class by adding fields for gate logic (like `lastInTime` and `inside`).

*   **Polymorphism:** 
    *   **Where it's used:**
        1.  **Interface implementation:** `FaceDatabase` implements `FaceRecognizer`. This means `FaceDatabase` acts polymorphically as a generic recognizer when needed.
        2.  **Method Overriding:** `AuthorizedPerson` overrides the standard `Object.toString()` method to provide a custom string representation when logging out personnel status.

---

## 2. Class Dependencies (Who Imports Who)

The system follows a clear Controller-Service-Entity architectural pattern:

*   **`GateSystemDemo` (Main UI/Entry Point) imports:**
    *   `GateController` (to orchestrate the detection logic)
    *   `FaceDatabase` (to initialize the data access layer)
    *   `AuthorizedPerson` (to list out the campus status UI)

*   **`GateController` (Business Logic Orchestrator) imports:**
    *   `FaceDatabase` (to submit detected faces for recognition)
    *   `AuthorizedPerson` (to read data about the person and update their Entry/Exit state)

*   **`FaceDatabase` (Data Access / Service Layer) imports:**
    *   `AuthorizedPerson` (To maintain lists of users and return matched individuals)
    *   `FaceRecognizer` (Implements this interface)

*   **`AuthorizedPerson` & `FaceEntity` (Data Models):**
    *   These do not import controllers or services. Because `AuthorizedPerson` and `FaceEntity` belong to the same `com.gate.entity` package, `AuthorizedPerson` implicitly relies on `FaceEntity`.
    *   *This unidirectional flow (Controllers -> Services -> Entities) is a great software architecture practice.*

---

## 3. Demo Test Path (From Input to Output)

If you run the program and select **Option 2: Live System Demonstration (Gate Entry Simulation)**, here is the exact path the program takes step-by-step:

1.  **Initialization:** `GateSystemDemo.main()` creates a `FaceDatabase` (loading `database.json`) and a `GateController` (loading the Haar Cascade XML file for OpenCV).
2.  **Starting Demo:** The user presses `2`. `GateSystemDemo` triggers `runLiveDemo(false)` (false meaning it's an Entry, not an Exit).
3.  **Capturing Input:** The webcam turns on via OpenCV's `VideoCapture(0)`. A `while(true)` loop begins reading continuous camera frames into an OpenCV `Mat` object.
4.  **Throttling:** Every 8 seconds (to prevent log spamming), the `frame` is passed to `GateController.grantAccess(frame, false)`.
5.  **Detection & Encoding (GateController):** 
    *   The controller converts the image to grayscale and uses the pre-trained `faceDetector` to find faces.
    *   If a face is found, it crops the face out of the image and passes it to `encodeFace()`.
    *   `encodeFace()` crushes the image down to 30x30 pixels and flattens it into an array (`double[]`) of 900 features representing that unique face.
6.  **Recognition check (FaceDatabase):**
    *   The controller passes this 900-length array to `db.recognize(encoding)`.
    *   `FaceDatabase` loops through every `AuthorizedPerson` in its system, performing a "Cosine Similarity" math calculation comparing your live face to their saved face.
    *   If the similarity score is > 0.85, it returns that `AuthorizedPerson` object back to the Controller.
7.  **Access Rules & State Updates (GateController):**
    *   The Controller looks at the matched `AuthorizedPerson` and checks `person.isInside()`.
    *   If they are already inside, it denies entry.
    *   If they are outside, it updates `person.setInside(true)`, sets the current `lastInTime`, and logs "Entry Granted" into `access_logs.txt`. It saves the database via `db.saveDatabase()`.
    *   The method returns `1` (Access Granted).
8.  **Output (GateSystemDemo):**
    *   Back in the demo loop, seeing a `1` returned causes it to print `">>> Gate OPENING! <<<"` to the console.
    *   It triggers an audible `Toolkit.getDefaultToolkit().beep()` sound.
