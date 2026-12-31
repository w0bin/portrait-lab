package dk.w0bz.portrait;

import org.jsoup.Jsoup;
import java.io.File;
import java.util.*;

class GuideTest {
    public static void main(String[] args)throws Exception{
        String sample="<h1>Test</h1><h2>Supplies</h2><div class='checklist'><ul>"+
            "<li>Tools<ul><li>Axe</li></ul></li><li>Logs</li></ul></div>";
        GuideData list=new GuideData(Jsoup.parse(sample),GuideData.IRON);
        assert list.steps.size()==1;
        assert list.steps.get(0).lines.size()==3;
        assert list.steps.get(0).lines.get(1).depth==1;
        assert !GuideData.valid("https://example.com/w/Test");
        assert !GuideData.valid("javascript:alert(1)");
        if(args.length==0)return;
        GuideData d=new GuideData(Jsoup.parse(new File(args[0]),"UTF-8",GuideData.IRON),GuideData.IRON);
        Set<String> ids=new HashSet<>();
        for(GuideData.Step step:d.steps)assert ids.add(step.id):step.id;
        assert ids.contains("quest/Biohazard");
        for(GuideData.Step step:d.steps){
            if(step.title.equals("Biohazard"))assert step.lines.stream().filter(l->l.task).count()>=5;
            if(step.id.equals("quest/Enter the Abyss"))assert step.lines.get(0).text.contains("Biohazard");
        }
        System.out.println(ids.size()+" unique steps");
    }
}
