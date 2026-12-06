## Running the Instructor Login GUI

### Steps to Run
1. Open the `Team4-CS611` repository in VS Code.
2. Navigate to `src/gui/LoginFrameTest.java`.
3. Run the `main()` method using VS Code.

### Test Credentials
- **Username:** admin
- **Password:** admin

### Supported Test Scenarios
- Empty username or password — mandatory field validation message.
- Incorrect credentials — login failure message.
- Correct credentials — login success message.

### Testing the BaseFrame Superclass
Run `src/gui/TestBaseFrame.java` to test the reusable GUI components and layout.

### Additional Notes
- The BU logo is loaded as a classpath resource from `src/icons/`.
- GUI appearance may vary slightly between Windows and macOS due to Swing's default Look and Feel.
- Dashboard navigation is currently pending implementation.