package eu.howarth.fin.optics.resource;

import eu.howarth.fin.optics.dto.ProjectionRequest;
import eu.howarth.fin.optics.dto.ProjectionResponse;
import eu.howarth.fin.optics.dto.ScenarioDefinition;
import eu.howarth.fin.optics.mapper.FinancialItemMapper;
import eu.howarth.fin.planning.BankAccount;
import eu.howarth.fin.planning.FinancialItem;
import eu.howarth.fin.planning.FinancialModel;
import eu.howarth.fin.planning.ModelProjection;
import eu.howarth.fin.planning.RealTermsAdjuster;
import eu.howarth.fin.planning.RealTermsProjection;
import eu.howarth.fin.priceindex.IndexSeries;
import eu.howarth.fin.priceindex.PriceIndexDataset;
import eu.howarth.fin.priceindex.PriceIndexDatasetLoader;
import eu.howarth.fin.priceindex.projection.ConstantIndexProjection;
import eu.howarth.fin.priceindex.projection.PriceIndexProjector;
import eu.howarth.fin.priceindex.scenario.IndexScenario;
import eu.howarth.fin.priceindex.scenario.IndexScenarioSet;
import io.smallrye.common.annotation.Blocking;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Path("/api")
public class ProjectionResource {

    private static final PriceIndexDataset HISTORICAL = PriceIndexDatasetLoader.bundled(IndexSeries.RPI);

    @POST
    @Path("/projection")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Blocking
    public ProjectionResponse project(ProjectionRequest request) {
        required(request, "request body");
        YearMonth from = YearMonth.parse(required(request.from(), "from"));
        YearMonth to   = YearMonth.parse(required(request.to(), "to"));
        YearMonth base = YearMonth.parse(required(request.base(), "base"));

        List<FinancialItem> items = new ArrayList<>(required(request.items(), "items").stream()
                .map(FinancialItemMapper::toModel)
                .toList());

        BigDecimal startingCash = request.startingCash();
        if (startingCash != null && startingCash.compareTo(BigDecimal.ZERO) != 0) {
            items.add(0, new BankAccount("Starting cash", "", startingCash));
        }

        ModelProjection nominal = new FinancialModel(items).project(from, to);

        RealTermsProjection realTerms = null;
        if (request.scenarios() != null && !request.scenarios().isEmpty()) {
            realTerms = RealTermsAdjuster.adjust(nominal, buildScenarioSet(request.scenarios(), to), base);
        }

        return ProjectionResponse.from(nominal, realTerms);
    }

    /** A missing field is the caller's mistake: IllegalArgumentException becomes a 400 that names it. */
    private static <T> T required(T value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value;
    }

    private IndexScenarioSet buildScenarioSet(List<ScenarioDefinition> defs, YearMonth to) {
        List<IndexScenario> scenarios = defs.stream()
                .map(def -> {
                    PriceIndexDataset projected = PriceIndexProjector.project(
                            HISTORICAL, new ConstantIndexProjection(def.annualRate()), to);
                    return new IndexScenario(def.name(), projected);
                })
                .toList();
        return new IndexScenarioSet(scenarios);
    }
}
