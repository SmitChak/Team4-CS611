package gui;

import models.Course;

public class CourseFrame extends  BaseFrame{
    
    private Course course;

    CourseFrame(Course course)
    {
        super("Grading Assistant", 750, 700);
        this.course = course;
        createHeader("Update Course", getTitle(), rootPaneCheckingEnabled);
        initializeFrame();
    }

    void initializeFrame()
    {

    }
}
