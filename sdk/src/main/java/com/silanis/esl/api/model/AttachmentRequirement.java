package com.silanis.esl.api.model;
//
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.silanis.esl.api.util.SchemaSanitizer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
@JsonIgnoreProperties(ignoreUnknown=true)
public class AttachmentRequirement extends Entity
      implements java.io.Serializable
{
    
    // Dirty Flag Constants
    @JsonIgnore
    public static final String FIELD_COMMENT = "comment";
    @JsonIgnore
    public static final String FIELD_DATA = "data";
    @JsonIgnore
    public static final String FIELD_DESCRIPTION = "description";
    @JsonIgnore
    public static final String FIELD_ID = "id";
    @JsonIgnore
    public static final String FIELD_NAME = "name";
    @JsonIgnore
    public static final String FIELD_REQUIRED = "required";
    @JsonIgnore
    public static final String FIELD_STATUS = "status";
    @JsonIgnore
    public static final String FIELD_FILES = "files";
    @JsonIgnore
    public static final String FIELD_ATTACHMENT_TYPE = "attachmentType";
    @JsonIgnore
    public static final String FIELD_EXTRACTION_ENABLED = "extractionEnabled";
    @JsonIgnore
    public static final String FIELD_VERSION = "version";

    // Empty Constructor
    public AttachmentRequirement ( ) {}

    // Fields
    protected String _comment = "";
    protected String _description = "";
    protected Boolean _required = true;
    protected String _status = "INCOMPLETE";
    protected List<AttachmentFile> files = new ArrayList<AttachmentFile>();
    protected String _attachmentType = null;
    protected Boolean _extractionEnabled = null;
    protected Integer _version = null;
    
    // Accessors
        
    
    public AttachmentRequirement setComment( String value ){
        value = SchemaSanitizer.sanitize(value);
        value = SchemaSanitizer.trim(value);
        // TODO With proper compare
        // if ( this._comment == value ) return this;
        this._comment = value;
        setDirty(FIELD_COMMENT);
        return this;
    }
    // Used internally by aws. Invokes a the corresponding setter if the value is not null
    @JsonIgnore
    public AttachmentRequirement safeSetComment( String value ){
        if ( value != null ) { this.setComment( value ); }
        return this;
    }
    public String getComment(){
        return _comment;
    }
    
        
    
    @Override
    public AttachmentRequirement setData( Map<String, Object> value ){
        super.setData(value);
        return this;
    }
    // Used internally by aws. Invokes a the corresponding setter if the value is not null
    @JsonIgnore
    public AttachmentRequirement safeSetData( Map<String, Object> value ){
        if ( value != null ) { this.setData( value ); }
        return this;
    }
    
        
    
    public AttachmentRequirement setDescription( String value ){
        value = SchemaSanitizer.sanitize(value);
        value = SchemaSanitizer.trim(value);
        // TODO With proper compare
        // if ( this._description == value ) return this;
        this._description = value;
        setDirty(FIELD_DESCRIPTION);
        return this;
    }
    // Used internally by aws. Invokes a the corresponding setter if the value is not null
    @JsonIgnore
    public AttachmentRequirement safeSetDescription( String value ){
        if ( value != null ) { this.setDescription( value ); }
        return this;
    }
    public String getDescription(){
        return _description;
    }
    
        
    
    @Override
    public AttachmentRequirement setId( String value ){
        super.setId(value);
        return this;
    }
    // Used internally by aws. Invokes a the corresponding setter if the value is not null
    @JsonIgnore
    public AttachmentRequirement safeSetId( String value ){
        if ( value != null ) { this.setId( value ); }
        return this;
    }
    
        
    
    @Override
    public AttachmentRequirement setName( String value ){
        super.setName(value);
        return this;
    }
    // Used internally by aws. Invokes a the corresponding setter if the value is not null
    @JsonIgnore
    public AttachmentRequirement safeSetName( String value ){
        if ( value != null ) { this.setName( value ); }
        return this;
    }
    
        
    
    public AttachmentRequirement setRequired( Boolean value ){
        SchemaSanitizer.throwOnNull(FIELD_REQUIRED,value);
        // TODO With proper compare
        // if ( this._required == value ) return this;
        this._required = value;
        setDirty(FIELD_REQUIRED);
        return this;
    }
    // Used internally by aws. Invokes a the corresponding setter if the value is not null
    @JsonIgnore
    public AttachmentRequirement safeSetRequired( Boolean value ){
        if ( value != null ) { this.setRequired( value ); }
        return this;
    }
    public Boolean getRequired(){
        return _required;
    }
    @JsonIgnore
    public boolean evalRequired(){
        return _required == null ? false : _required.booleanValue();
    }
    
        
    
    public AttachmentRequirement setStatus( String value ){
        SchemaSanitizer.throwOnNull(FIELD_STATUS,value);
        // TODO With proper compare
        // if ( this._status == value ) return this;
        this._status = value;
        setDirty(FIELD_STATUS);
        return this;
    }
    // Used internally by aws. Invokes a the corresponding setter if the value is not null
    @JsonIgnore
    public AttachmentRequirement safeSetStatus( String value ){
        if ( value != null ) { this.setStatus( value ); }
        return this;
    }
    public String getStatus(){
        return _status;
    }


    public AttachmentRequirement setAttachmentType( String value ){
        value = SchemaSanitizer.sanitize(value);
        value = SchemaSanitizer.trim(value);
        this._attachmentType = value;
        setDirty(FIELD_ATTACHMENT_TYPE);
        return this;
    }
    @JsonIgnore
    public AttachmentRequirement safeSetAttachmentType( String value ){
        if ( value != null ) { this.setAttachmentType( value ); }
        return this;
    }
    public String getAttachmentType(){
        return _attachmentType;
    }

    public AttachmentRequirement setExtractionEnabled( Boolean value ){
        this._extractionEnabled = value;
        setDirty(FIELD_EXTRACTION_ENABLED);
        return this;
    }

    @JsonIgnore
    public AttachmentRequirement safeSetExtractionEnabled( Boolean value ){
        if ( value != null ) { this.setExtractionEnabled( value ); }
        return this;
    }

    public Boolean getExtractionEnabled(){
        return _extractionEnabled;
    }

    @JsonIgnore
    public boolean evalExtractionEnabled(){
        return _extractionEnabled != null && _extractionEnabled;
    }

    public AttachmentRequirement setFiles(List<AttachmentFile> value) {
        SchemaSanitizer.throwOnNull(FIELD_FILES,value);
        this.files = value;
        setDirty(FIELD_FILES);
        return this;
    }

    public List<AttachmentFile> getFiles() {
        return files;
    }

    public AttachmentRequirement setVersion(Integer value) {
        this._version = value;
        setDirty(FIELD_VERSION);
        return this;
    }

    @JsonIgnore
    public AttachmentRequirement safeSetVersion(Integer value) {
        if (value != null) {
            this.setVersion(value);
        }
        return this;
    }

    public Integer getVersion() {
        return _version;
    }
}
