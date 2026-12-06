package tn.unifind.config;

import tn.unifind.dao.ReportDao;
import tn.unifind.dao.impl.ReportDaoImpl;
import tn.unifind.service.MatchService;
import tn.unifind.service.ReportService;
import tn.unifind.soap.client.MatchingClient;
import tn.unifind.xml.XmlToolsService;

 
public final class AppContext {

    private static final ReportDao REPORT_DAO = new ReportDaoImpl();
    private static final ReportService REPORT_SERVICE = new ReportService(REPORT_DAO);
    private static final MatchingClient MATCHING_CLIENT = new MatchingClient(AppConfig.soapWsdlUrl());
    private static final MatchService MATCH_SERVICE = new MatchService(REPORT_SERVICE, REPORT_DAO, MATCHING_CLIENT);
    private static final XmlToolsService XML_SERVICE = new XmlToolsService(REPORT_SERVICE);

    private AppContext() { }

    public static ReportService reportService() { return REPORT_SERVICE; }
    public static MatchService matchService() { return MATCH_SERVICE; }
    public static MatchingClient matchingClient() { return MATCHING_CLIENT; }
    public static XmlToolsService xmlService() { return XML_SERVICE; }
}
