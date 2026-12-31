package dk.w0bz.portrait;

import java.util.*;
import java.net.*;
import java.io.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.*;
import org.jsoup.select.Elements;

// Parse the live Wiki without executing page scripts or exposing a JavaScript bridge.
final class GuideData {
    static final String BASE="https://oldschool.runescape.wiki/w/";
    static final String IRON=BASE+"Optimal_quest_guide/Ironman";
    final String url,title;
    final List<Step> steps=new ArrayList<>();
    static final class Line {
        final String text;
        final boolean task;
        int depth;
        Line(String text,boolean task){this.text=text;this.task=task;}
    }
    static final class Step {
        final String id,title;
        String link="",place="";
        final List<Line> lines=new ArrayList<>();
        Step(String id,String title){this.id=id;this.title=title;}
    }
    static boolean valid(String url){
        return url!=null && url.startsWith(BASE) && url.length()<2048
            && !url.substring(BASE.length()).contains(":") && !url.contains("?");
    }
    static GuideData fetch(String url)throws IOException{
        if(!valid(url))throw new IOException();
        HttpURLConnection conn=(HttpURLConnection)new URL(url).openConnection();
        conn.setConnectTimeout(7000);conn.setReadTimeout(12000);
        conn.setRequestProperty("User-Agent","PortraitLab/1.20 (https://github.com/w0bin/portrait-lab)");
        conn.setInstanceFollowRedirects(false);
        try{
            if(conn.getResponseCode()!=200)throw new IOException();
            try(InputStream in=conn.getInputStream()){
                ByteArrayOutputStream bytes=new ByteArrayOutputStream();
                byte[] buf=new byte[16384];
                for(int n;(n=in.read(buf))!=-1;){
                    if(bytes.size()+n>5000000)throw new IOException();
                    bytes.write(buf,0,n);
                }
                return new GuideData(Jsoup.parse(bytes.toString("UTF-8"),url),url);
            }
        }finally{conn.disconnect();}
    }
    private static void lines(Step step,Element root){
        // Keep instructions interleaved with their tasks, including nested lists.
        if(root.selectFirst("li")==null){
            if(!root.text().isEmpty())step.lines.add(new Line(root.text(),false));
            return;
        }
        Element paragraph=new Element("div");
        for(Node node:root.childNodes()){
            if(!(node instanceof Element)){
                if(node instanceof TextNode)paragraph.appendChild(node.clone());
                continue;
            }
            Element e=(Element)node;
            if(!e.isBlock() && !e.is("br") && e.selectFirst("li")==null){
                paragraph.appendChild(e.clone());continue;
            }
            if(!paragraph.text().isEmpty())step.lines.add(new Line(paragraph.text(),false));
            paragraph.empty();
            if(e.is("li")){
                Element copy=e.clone();
                copy.select("ul,ol").remove();
                if(!copy.text().isEmpty()){
                    Line line=new Line(copy.text(),true);
                    for(Element ancestor:e.parents())if(ancestor.is("li"))line.depth++;
                    step.lines.add(line);
                }
                for(Element nested:e.children())if(nested.is("ul,ol"))lines(step,nested);
            }else if(e.is("ul,ol") || e.selectFirst("li")!=null)lines(step,e);
            else if(!e.text().isEmpty())step.lines.add(new Line(e.text(),false));
        }
        if(!paragraph.text().isEmpty())step.lines.add(new Line(paragraph.text(),false));
    }
    GuideData(Document doc,String url){
        this.url=url;
        Element heading=doc.selectFirst("h1");
        title=heading==null?doc.title():heading.text();
        doc.select("script,style,sup.reference,.mw-editsection").remove();
        for(Element floor:doc.select(".floornumber-us"))floor.before(new TextNode(" / "));
        for(Element image:doc.select("img[alt]")){
            String alt=image.attr("alt");
            if(!alt.isEmpty() && image.closest(".scp")==null)image.after(new TextNode(" "+alt+" "));
        }
        for(Element row:doc.select("table.oqg-table tr[data-rowid],table.oqg-table tr[data-skill]")){
            if(row.hasAttr("data-skill")){
                steps.add(new Step("skill/"+row.attr("data-skill")+"/"+row.attr("data-skill-level"),row.text()));
                continue;
            }
            Elements cells=row.children();
            if(cells.size()<2)continue;
            Step step=new Step("quest/"+row.attr("data-rowid"),cells.first().text());
            Element link=cells.get(1).selectFirst("a[href]");
            if(link==null)link=cells.first().selectFirst("a[href]");
            if(link!=null && valid(link.absUrl("href")))step.link=link.absUrl("href");
            if(cells.size()>=6)lines(step,cells.get(5));
            if(cells.size()>=7)step.place=cells.get(6).text();
            steps.add(step);
        }
        if(!steps.isEmpty())return;
        String section=title;
        for(Element el:doc.select("h2,h3,ul.checklist,div.checklist > ul")){
            if(el.is("h2,h3")){section=el.text();continue;}
            if(el.selectFirst("li")==null)continue;
            Step step=new Step("list/"+section+"/"+el.selectFirst("li").text(),section);
            lines(step,el);
            steps.add(step);
        }
    }
}
