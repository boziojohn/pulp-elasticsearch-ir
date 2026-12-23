public class PULP {
    private String type;
    private String author;
    private  String editor;
    private String title;
    private String booktitle;
    private String journal;
    private int year;
    private  String url;
    private String doi;
    private String biburl;
    private String bibsource;


    /*** Class constructor ***/
    public PULP(String type , String author , String editor , String title , String booktitle , String journal , int year , String url , String doi , String biburl , String bibsource){
        this.type = type;
        this.author = author;
        this.editor = editor;
        this.title = title;
        this.booktitle = booktitle;
        this.journal = journal;
        this.year = year;
        this.url = url;
        this.doi = doi;
        this.biburl = biburl;
        this.bibsource = bibsource;
    }

    /*** Getters and setters ***/

    public String get_type(){
        return type;
    }

    public void set_type(String type){
        this.type = type;
    }

    public String get_editor(){
        return editor;
    }

    public void set_editor(String editor){
        this.editor = editor;
    }

    public String get_author(){
        return author;
    }

    public void set_author(String author){
        this.author = author;
    }


    public String get_title(){
        return title;
    }

    public void set_title(String title){
        this.title = title;
    }

    public String get_booktitle(){
        return booktitle;
    }

    public void set_booktitle(String booktitle){
        this.booktitle = booktitle;
    }

    public String get_journal(){
        return journal;
    }

    public void set_journal(String journal){
        this.journal = journal;
    }

    public int get_year(){
        return year;
    }

    public void set_year(int year){
        this.year = year;
    }


    public String get_url(){
        return url;
    }

    public void set_url(String url){
        this.url = url;
    }



    public String get_doi(){
        return doi;
    }

    public void set_doi(String doi){
        this.doi = doi;
    }

    public String get_biburl(){
        return biburl;
    }

    public void set_biburl(String biburl){
        this.biburl = biburl;
    }

    public String get_bibsource(){
        return bibsource;
    }

    public void set_bibsource(String bibsource){
        this.bibsource = bibsource;
    }
}



