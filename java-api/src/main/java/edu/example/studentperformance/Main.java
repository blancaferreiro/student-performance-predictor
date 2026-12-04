
package edu.example.studentperformance;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {

    public static void main(String[] args)
            throws IOException, InterruptedException {

        StudentRepository repository = new StudentRepository();
        SubjectRepository subjectRepository = new SubjectRepository();
        CourseRepository courseRepository = new CourseRepository();
        EnrollmentRepository enrollmentRepository = new EnrollmentRepository();

        Database.initializeSchema();

        AcademicEventPublisher eventPublisher = new AcademicEventPublisher();
        eventPublisher.register(
                new NotificationObserver(new NotificationRepository())
        );
        eventPublisher.register(
                new ActivityLogObserver(new ActivityLogRepository())
        );

        AppConfig config = AppConfig.getInstance();
        ReportClient reportClient = new ReportClient(config.getReportServiceUrl());
        ReportGenerator reportGenerator = new PythonReportAdapter(reportClient);

        PredictionClient predictionClient = new PredictionClient(
                config.getPredictionServiceUrl()
        );
        PredictionService predictionService = new PredictionService(
                predictionClient,
                repository,
                subjectRepository
        );
        PredictionController predictionController =
                new PredictionController(predictionService);

        AcademicReportFacade reportFacade = new AcademicReportFacade(
                repository,
                subjectRepository,
                courseRepository,
                reportGenerator,
                predictionService
        );

        StudentService service = new StudentService(
                repository,
                subjectRepository,
                courseRepository,
                eventPublisher
        );

        StudentController controller = new StudentController(
                service,
                reportFacade
        );

        SubjectService subjectService = new SubjectService(subjectRepository);
        SubjectController subjectController = new SubjectController(subjectService);

        CourseService courseService = new CourseService(courseRepository);
        CourseController courseController = new CourseController(courseService);

        EnrollmentService enrollmentService = new EnrollmentService(
                enrollmentRepository,
                repository,
                subjectRepository,
                courseRepository,
                eventPublisher
        );

        EnrollmentController enrollmentController =
                new EnrollmentController(enrollmentService);

        NotificationService notificationService = new NotificationService(
                new NotificationRepository()
        );
        NotificationController notificationController =
                new NotificationController(notificationService);

        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0
        );

        server.createContext("/students", controller);
        server.createContext("/api/subjects", subjectController);
        server.createContext("/api/courses", courseController);
        server.createContext("/api/enrollments", enrollmentController);
        server.createContext("/api/predict", predictionController);
        server.createContext("/api/notifications", notificationController);

        server.createContext("/subjects", new StaticFileHandler());
        server.createContext("/courses", new StaticFileHandler());
        server.createContext("/notifications", new StaticFileHandler());
        server.createContext("/", new StaticFileHandler());

        server.start();

        System.out.println(
                "Student Performance Predictor is running at http://localhost:8080"
        );
    }
}
