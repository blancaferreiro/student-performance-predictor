package edu.example.studentperformance;

public abstract class ReportDecorator extends AcademicReport {

    protected final AcademicReport delegate;

    protected ReportDecorator(AcademicReport delegate) {
        super(
                delegate.getStudentId(),
                delegate.getStudentName(),
                delegate.getAcademicYear(),
                delegate.getRecords()
        );
        this.delegate = delegate;
        setExtras(delegate.getExtras().copy());
    }

    @Override
    public String getFormat() {
        return delegate.getFormat();
    }

    public AcademicReport getDelegate() {
        return delegate;
    }
}
