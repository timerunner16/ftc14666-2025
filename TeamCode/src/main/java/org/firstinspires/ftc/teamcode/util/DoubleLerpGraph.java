package org.firstinspires.ftc.teamcode.util;

import java.util.List;
import java.util.ArrayList;


public class DoubleLerpGraph {
    private List<Double> m_x = null;
    private List<Double> m_y = null;
    
    public DoubleLerpGraph() {
        m_x = new ArrayList<Double>();
        m_y = new ArrayList<Double>();
    }
    
    public void add(Double x, Double y) {
        m_x.add(x);
        m_y.add(y);
        m_x.sort(null);
        m_y.sort(null);
    }
    
    public Double interpolate(Double x) {
        if (m_x.size() == 0) return 0.0;
        if (m_x.size() == 1) return m_y.get(0);
        for (int i = 0; i < m_x.size()-1; i++) {
            if (m_x.get(i) <= x && m_x.get(i+1) >= x) {
                double t = (x-m_x.get(i+1))/(m_x.get(i)-m_x.get(i+1));
                double a = m_y.get(i);
                double b = m_y.get(i+1);
                return a + (b-a)*t;
            }
        }
        return m_y.get(m_y.size()-1);
    }
}
