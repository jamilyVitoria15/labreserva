<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="raiz" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/jsp/fragmentos/cabecalho.jsp">
  <jsp:param name="titulo" value="Nova reserva" />
</jsp:include>
<h1>Nova reserva</h1>
<form method="post" action="${raiz}/reservas/nova">
  <label for="laboratorioId">Laboratório</label>
  <select id="laboratorioId" name="laboratorioId" required>
    <option value="">Selecione...</option>
    <c:forEach var="lab" items="${laboratorios}">
      <option value="${lab.id}" ${lab.id == formReserva.laboratorioId ? 'selected' : ''}>
        <c:out value="${lab.codigo} - ${lab.nome}" /> (<c:out value="${lab.capacidade}" /> lugares)
      </option>
    </c:forEach>
  </select>

  <label for="data">Data</label>
  <input type="date" id="data" name="data" value="${formReserva.data}" required>

  <label for="horaInicio">Hora de início</label>
  <input type="time" id="horaInicio" name="horaInicio" step="3600" value="${formReserva.horaInicio}" required>

  <label for="horaFim">Hora de fim</label>
  <input type="time" id="horaFim" name="horaFim" step="3600" value="${formReserva.horaFim}" required>

  <label for="participantes">Participantes</label>
  <input type="number" id="participantes" name="participantes" min="1"
         value="${formReserva.participantes > 0 ? formReserva.participantes : ''}" required>

  <label for="finalidade">Finalidade (5 a 200 caracteres)</label>
  <textarea id="finalidade" name="finalidade" rows="3" maxlength="200" required><c:out value="${formReserva.finalidade}" /></textarea>

  <c:if test="${usuarioLogado.perfil == 'PROFESSOR' || usuarioLogado.perfil == 'ADMIN'}">
    <label>
      <input type="checkbox" name="recorrente" value="1" ${recorrente ? 'checked' : ''}>
      Repetir toda semana
    </label>
    <label for="semanas">Número de semanas (2 a 8)</label>
    <input type="number" id="semanas" name="semanas" min="2" max="8" value="${semanas}">
  </c:if>

  <button type="submit">Reservar</button>
</form>
<jsp:include page="/WEB-INF/jsp/fragmentos/rodape.jsp" />
