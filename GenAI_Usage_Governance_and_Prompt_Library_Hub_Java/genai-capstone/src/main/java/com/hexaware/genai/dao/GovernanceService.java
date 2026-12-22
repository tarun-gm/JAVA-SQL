package com.hexaware.genai.dao;

import com.hexaware.genai.exception.*;
import com.hexaware.genai.util.DbConnection;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class GovernanceService implements IGovernanceService {
    private final Connection connection;
    public GovernanceService() throws SQLException { this.connection = DbConnection.getConnection(); }

    private void required(String value, String field) throws ValidationException {
        if (value == null || value.isBlank()) throw new ValidationException(field + " cannot be empty.");
    }
    private void positive(BigDecimal value, String field) throws ValidationException {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) throw new ValidationException(field + " must be greater than zero.");
    }
    private void requireRecord(String table, String idColumn, int id) throws SQLException, RecordNotFoundException {
        try (PreparedStatement ps=connection.prepareStatement("SELECT 1 FROM " + table + " WHERE " + idColumn + "=?")) {
            ps.setInt(1,id); try(ResultSet rs=ps.executeQuery()){if(!rs.next()) throw new RecordNotFoundException(table + " record " + id + " was not found.");}
        }
    }
    private int insert(String sql, Binder binder) throws SQLException {
        try(PreparedStatement ps=connection.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){binder.bind(ps);ps.executeUpdate();try(ResultSet rs=ps.getGeneratedKeys()){if(rs.next())return rs.getInt(1);}}
        throw new SQLException("Insert did not return a generated ID.");
    }
    @FunctionalInterface private interface Binder { void bind(PreparedStatement ps) throws SQLException; }

    public int addDepartment(String name,String description) throws GovernanceException {
        required(name,"Department name"); try{return insert("INSERT INTO department(department_name,description) VALUES(?,?)",p->{p.setString(1,name);p.setString(2,description);});}catch(SQLException e){throw new GovernanceException("Could not add department: "+e.getMessage());}
    }
    public int addUser(int departmentId,String name,String email,String role) throws GovernanceException {
        required(name,"Name");required(email,"Email");required(role,"Role");try{requireRecord("department","department_id",departmentId);return insert("INSERT INTO app_user(department_id,full_name,email,role) VALUES(?,?,?,?)",p->{p.setInt(1,departmentId);p.setString(2,name);p.setString(3,email);p.setString(4,role);});}catch(SQLException e){throw new GovernanceException("Could not add user: "+e.getMessage());}
    }
    public int addModel(String name,String provider,BigDecimal price,boolean approved) throws GovernanceException {
        required(name,"Model name");required(provider,"Provider");positive(price,"Price");try{return insert("INSERT INTO ai_model(model_name,provider,price_per_1000_tokens,approved) VALUES(?,?,?,?)",p->{p.setString(1,name);p.setString(2,provider);p.setBigDecimal(3,price);p.setBoolean(4,approved);});}catch(SQLException e){throw new GovernanceException("Could not add model: "+e.getMessage());}
    }
    public int createPrompt(int authorId,String title,String promptText) throws GovernanceException {
        required(title,"Prompt title");required(promptText,"Prompt text");try{requireRecord("app_user","user_id",authorId);return insert("INSERT INTO prompt_template(author_id,title,prompt_text,status) VALUES(?,?,?,'Draft')",p->{p.setInt(1,authorId);p.setString(2,title);p.setString(3,promptText);});}catch(SQLException e){throw new GovernanceException("Could not create prompt: "+e.getMessage());}
    }
    public void updatePromptStatus(int promptId,String status) throws GovernanceException {
        if(!List.of("Draft","InReview","Approved","Retired").contains(status))throw new ValidationException("Status must be Draft, InReview, Approved or Retired.");
        try{requireRecord("prompt_template","prompt_id",promptId);try(PreparedStatement ps=connection.prepareStatement("UPDATE prompt_template SET status=? WHERE prompt_id=?")){ps.setString(1,status);ps.setInt(2,promptId);ps.executeUpdate();}}catch(SQLException e){throw new GovernanceException("Could not update prompt: "+e.getMessage());}
    }
    public int addTag(String tagName) throws GovernanceException {required(tagName,"Tag name");try{return insert("INSERT INTO tag(tag_name) VALUES(?)",p->p.setString(1,tagName));}catch(SQLException e){throw new GovernanceException("Could not add tag: "+e.getMessage());}}
    public void attachTag(int promptId,int tagId) throws GovernanceException {try{requireRecord("prompt_template","prompt_id",promptId);requireRecord("tag","tag_id",tagId);try(PreparedStatement ps=connection.prepareStatement("INSERT IGNORE INTO prompt_tag(prompt_id,tag_id) VALUES(?,?)")){ps.setInt(1,promptId);ps.setInt(2,tagId);ps.executeUpdate();}}catch(SQLException e){throw new GovernanceException("Could not attach tag: "+e.getMessage());}}
    public void setBudget(int departmentId,String month,BigDecimal amount) throws GovernanceException {
        positive(amount,"Budget");YearMonth ym;try{ym=YearMonth.parse(month);}catch(Exception e){throw new ValidationException("Month must use YYYY-MM format.");}
        try{requireRecord("department","department_id",departmentId);try(PreparedStatement ps=connection.prepareStatement("INSERT INTO budget(department_id,budget_month,budget_amount) VALUES(?,?,?) ON DUPLICATE KEY UPDATE budget_amount=VALUES(budget_amount)")){ps.setInt(1,departmentId);ps.setDate(2,Date.valueOf(ym.atDay(1)));ps.setBigDecimal(3,amount);ps.executeUpdate();}}catch(SQLException e){throw new GovernanceException("Could not set budget: "+e.getMessage());}
    }
    public BigDecimal logUsage(int departmentId,int userId,int modelId,int promptId,int inputTokens,int outputTokens) throws GovernanceException {
        if(inputTokens<0||outputTokens<0||(inputTokens+outputTokens)==0)throw new ValidationException("Token counts must be non-negative and total tokens must be greater than zero.");
        boolean oldAuto=true;
        try {
            requireRecord("department","department_id",departmentId);requireRecord("app_user","user_id",userId);requireRecord("ai_model","model_id",modelId);requireRecord("prompt_template","prompt_id",promptId);
            try(PreparedStatement ps=connection.prepareStatement("SELECT department_id FROM app_user WHERE user_id=?")){ps.setInt(1,userId);try(ResultSet rs=ps.executeQuery()){rs.next();if(rs.getInt(1)!=departmentId)throw new ValidationException("User does not belong to the selected department.");}}
            BigDecimal price;try(PreparedStatement ps=connection.prepareStatement("SELECT price_per_1000_tokens,approved FROM ai_model WHERE model_id=?")){ps.setInt(1,modelId);try(ResultSet rs=ps.executeQuery()){rs.next();if(!rs.getBoolean("approved"))throw new UnapprovedModelException("Usage blocked: AI model is not approved.");price=rs.getBigDecimal("price_per_1000_tokens");}}
            try(PreparedStatement ps=connection.prepareStatement("SELECT status FROM prompt_template WHERE prompt_id=?")){ps.setInt(1,promptId);try(ResultSet rs=ps.executeQuery()){rs.next();if(!"Approved".equals(rs.getString(1)))throw new UnapprovedPromptException("Usage blocked: prompt template is not approved.");}}
            BigDecimal cost=price.multiply(BigDecimal.valueOf((long)inputTokens+outputTokens)).divide(BigDecimal.valueOf(1000),6,RoundingMode.HALF_UP);
            oldAuto=connection.getAutoCommit();connection.setAutoCommit(false);
            BigDecimal budgetAmount;try(PreparedStatement ps=connection.prepareStatement("SELECT budget_amount FROM budget WHERE department_id=? AND budget_month=? FOR UPDATE")){ps.setInt(1,departmentId);ps.setDate(2,Date.valueOf(YearMonth.now().atDay(1)));try(ResultSet rs=ps.executeQuery()){if(!rs.next())throw new BudgetExceededException("No monthly budget is configured for this department.");budgetAmount=rs.getBigDecimal(1);}}
            BigDecimal used=BigDecimal.ZERO;try(PreparedStatement ps=connection.prepareStatement("SELECT COALESCE(SUM(total_cost),0) FROM usage_event WHERE department_id=? AND created_at>=? AND created_at<?")){ps.setInt(1,departmentId);ps.setTimestamp(2,Timestamp.valueOf(YearMonth.now().atDay(1).atStartOfDay()));ps.setTimestamp(3,Timestamp.valueOf(YearMonth.now().plusMonths(1).atDay(1).atStartOfDay()));try(ResultSet rs=ps.executeQuery()){rs.next();used=rs.getBigDecimal(1);}}
            BigDecimal projected=used.add(cost);if(projected.compareTo(budgetAmount)>0)throw new BudgetExceededException("Monthly budget exceeded. Usage blocked. Remaining budget: "+budgetAmount.subtract(used));
            int usageId=insert("INSERT INTO usage_event(department_id,user_id,model_id,prompt_id,input_tokens,output_tokens,total_cost) VALUES(?,?,?,?,?,?,?)",p->{p.setInt(1,departmentId);p.setInt(2,userId);p.setInt(3,modelId);p.setInt(4,promptId);p.setInt(5,inputTokens);p.setInt(6,outputTokens);p.setBigDecimal(7,cost);});
            connection.commit();if(projected.compareTo(budgetAmount.multiply(new BigDecimal("0.80")))>=0)System.out.println("WARNING: department has used at least 80% of its monthly budget.");return cost;
        } catch(GovernanceException e){try{connection.rollback();}catch(SQLException ignored){}throw e;}catch(SQLException e){try{connection.rollback();}catch(SQLException ignored){}throw new GovernanceException("Usage could not be logged: "+e.getMessage());}finally{try{connection.setAutoCommit(oldAuto);}catch(SQLException ignored){}}
    }
    public int createViolation(int usageId,String type,String description) throws GovernanceException {required(type,"Violation type");required(description,"Description");try{requireRecord("usage_event","usage_id",usageId);return insert("INSERT INTO violation(usage_id,violation_type,description,status,created_at) VALUES(?,?,?,'Open',NOW())",p->{p.setInt(1,usageId);p.setString(2,type);p.setString(3,description);});}catch(SQLException e){throw new GovernanceException("Could not create violation: "+e.getMessage());}}
    public void resolveViolation(int violationId,String note) throws GovernanceException {if(note==null||note.isBlank())throw new ViolationResolutionException("A resolution note is required before closing a violation.");try{requireRecord("violation","violation_id",violationId);try(PreparedStatement ps=connection.prepareStatement("UPDATE violation SET status='Resolved',resolution_note=? WHERE violation_id=?")){ps.setString(1,note);ps.setInt(2,violationId);ps.executeUpdate();}}catch(SQLException e){throw new GovernanceException("Could not resolve violation: "+e.getMessage());}}
    private List<String> queryLines(String sql,String parameter) throws SQLException {List<String> rows=new ArrayList<>();try(PreparedStatement ps=connection.prepareStatement(sql)){if(parameter!=null)ps.setString(1,parameter);try(ResultSet rs=ps.executeQuery()){ResultSetMetaData md=rs.getMetaData();while(rs.next()){StringBuilder b=new StringBuilder();for(int i=1;i<=md.getColumnCount();i++){if(i>1)b.append(" | ");b.append(md.getColumnLabel(i)).append(": ").append(rs.getString(i));}rows.add(b.toString());}}}return rows;}
    public List<String> reportCostByDepartment(String month) throws GovernanceException {try{YearMonth.parse(month);return queryLines("SELECT department_name,month_label,total_cost FROM vw_department_monthly_cost WHERE month_label=?",month);}catch(Exception e){throw new GovernanceException("Report failed. Enter month as YYYY-MM. "+e.getMessage());}}
    public List<String> reportMostUsedPrompts() throws GovernanceException {try{return queryLines("SELECT prompt_id,title,usage_count FROM vw_prompt_usage ORDER BY usage_count DESC,title",null);}catch(SQLException e){throw new GovernanceException("Report failed: "+e.getMessage());}}
    public List<String> reportViolationsByType() throws GovernanceException {try{return queryLines("SELECT violation_type,COUNT(*) AS violation_count FROM violation GROUP BY violation_type ORDER BY violation_type",null);}catch(SQLException e){throw new GovernanceException("Report failed: "+e.getMessage());}}
    public List<String> listPrompts() throws GovernanceException {try{return queryLines("SELECT prompt_id,title,status,author_id FROM prompt_template ORDER BY prompt_id",null);}catch(SQLException e){throw new GovernanceException(e.getMessage());}}
    public List<String> listViolations() throws GovernanceException {try{return queryLines("SELECT violation_id,usage_id,violation_type,status,resolution_note FROM violation ORDER BY violation_id",null);}catch(SQLException e){throw new GovernanceException(e.getMessage());}}
}
