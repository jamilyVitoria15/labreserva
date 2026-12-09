<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragmentos/cabecalho.jsp">
  <jsp:param name="titulo" value="Dashboard" />
</jsp:include>

<h1>Dashboard da semana</h1>

<h2>Ocupação por laboratório</h2>
<table>
  <tr><th>Laboratório</th><th>Ocupação</th></tr>
  <c:forEach var="o" items="${dashboard.ocupacaoSemana}">
    <tr><td><c:out value="${o.laboratorio}" /></td><td>${o.percentual}%</td></tr>
  </c:forEach>
</table>

<h2>Reservas por status</h2>
<table>
  <tr><th>Status</th><th>Total</th></tr>
  <c:forEach var="s" items="${dashboard.reservasPorStatus}">
    <tr><td><c:out value="${s.key}" /></td><td>${s.value}</td></tr>
  </c:forEach>
</table>

<h2>Laboratórios mais usados</h2>
<table>
  <tr><th>Laboratório</th><th>Reservas</th></tr>
  <c:forEach var="l" items="${dashboard.laboratoriosMaisUsados}">
    <tr><td><c:out value="${l.laboratorio}" /></td><td>${l.reservas}</td></tr>
  </c:forEach>
</table>

<p><strong>Horário de maior procura:</strong> <c:out value="${dashboard.horarioMaiorProcura}" /></p>
<p><strong>Usuários on-line:</strong> ${dashboard.usuariosOnline}</p>

<jsp:include page="/WEB-INF/jsp/fragmentos/rodape.jsp" />
