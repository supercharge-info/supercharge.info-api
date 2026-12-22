package com.redshiftsoft.tesla.dao.user;

import com.google.common.collect.Lists;
import com.redshiftsoft.tesla.dao.BaseDAO;
import com.redshiftsoft.tesla.dao.changelog.ChangeType;
import com.redshiftsoft.tesla.dao.site.SiteStatus;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.Array;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.annotation.Resource;

import static com.redshiftsoft.util.StringTools.isEmpty;

@Component
public class UserConfigDAO extends BaseDAO {

    @Resource
    private UserConfigMarkerDAO userConfigMarkerDAO;

    /**
     * Insert.
     */
    public void insert(Integer userId, UserConfig config) {
        getJdbcTemplate().update(new InsertUserConfigPreparedStatementCreator(userId, config));
        userConfigMarkerDAO.insert(userId, config.getCustomMarkers());
    }

    /**
     * Update.
     */
    public void update(Integer userId, UserConfig config) {
        getJdbcTemplate().update(new UpdateUserConfigPreparedStatementCreator(userId, config));
        userConfigMarkerDAO.delete(userId);
        userConfigMarkerDAO.insert(userId, config.getCustomMarkers());
    }

    /**
     * Get
     */
    public UserConfig getById(final Integer userId) {
        String SELECT_SQL = "SELECT * FROM user_config WHERE user_id=?";
        return getJdbcTemplate().queryForObject(SELECT_SQL, USER_CONFIG_ROW_MAPPER, userId);
    }

    private final RowMapper<UserConfig> USER_CONFIG_ROW_MAPPER = (rs, rowNum) -> {
        int userId = rs.getInt("user_id");

        String unitString = rs.getString("unit");
        Unit unit = (unitString == null) ? null : Unit.valueOf(unitString);

        //
        // default region/country
        //
        Integer regionId = (Integer) rs.getObject("region_id");
        Integer countryId = (Integer) rs.getObject("country_id");
        Array stateArr = rs.getArray("states");
        List<String> states = stateArr == null ? Lists.newArrayList() : Arrays.asList((String[]) stateArr.getArray());

        //
        // changes region/country
        //
        Integer changesRegionId = (Integer) rs.getObject("change_region_id");
        Integer changesCountryId = (Integer) rs.getObject("change_country_id");

        //
        // data region/country
        //
        Integer dataRegionId = (Integer) rs.getObject("data_region_id");
        Integer dataCountryId = (Integer) rs.getObject("data_country_id");

        //
        // charts region/country
        //
        Integer chartsRegionId = (Integer) rs.getObject("chart_region_id");
        Integer chartsCountryId = (Integer) rs.getObject("chart_country_id");

        Array statusArr = rs.getArray("site_status");
        List<SiteStatus> siteStatus = stateArr == null ? Lists.newArrayList() : Arrays.stream((String[]) statusArr.getArray()).map(SiteStatus::valueOf).collect(Collectors.toList());
        String changeString = rs.getString("change_type");
        ChangeType changeType = isEmpty(changeString) ? null : ChangeType.valueOf(changeString);
        Integer stallCount = (Integer) rs.getObject("stall_count");
        Integer powerKilowatt = (Integer) rs.getObject("power_kwatt");
        Boolean otherEVs = (Boolean) rs.getObject("other_evs");
        Boolean solarCanopy = (Boolean) rs.getObject("solar_canopy");
        Boolean battery = (Boolean) rs.getObject("battery");
        Array stallTypeArr =  rs.getArray("stall_type");
        List<String> stallType = stallTypeArr == null ? Lists.newArrayList() : Arrays.asList((String[]) stallTypeArr.getArray());
        Array plugTypeArr =  rs.getArray("plug_type");
        List<String> plugType = plugTypeArr == null ? Lists.newArrayList() : Arrays.asList((String[]) plugTypeArr.getArray());
        Array parkingArr = rs.getArray("parking_id");
        List<Integer> parkingId = parkingArr == null ? Lists.newArrayList() : Arrays.asList((Integer[]) parkingArr.getArray());
        Array openToArr = rs.getArray("open_to_id");
        List<Integer> openToId = openToArr == null ? Lists.newArrayList() : Arrays.asList((Integer[]) openToArr.getArray());
        String search = rs.getString("search");

        Double latitude = (Double) rs.getObject("map_latitude");
        Double longitude = (Double) rs.getObject("map_longitude");
        Integer zoom = (Integer) rs.getObject("map_zoom");

        String markerString = rs.getString("marker_type");
        MarkerType markerType = isEmpty(markerString) ? null : MarkerType.valueOf(markerString);
        Integer markerSize = (Integer) rs.getObject("marker_size");
        Integer clusterSize = (Integer) rs.getObject("cluster_size");

        Instant lastModified = Instant.ofEpochMilli(rs.getTimestamp("modified_date").getTime());
        int version = rs.getInt("version");

        List<UserConfigMarker> customMarkers = userConfigMarkerDAO.getById(userId);

        return new UserConfig(
                unit,
                regionId, countryId, states,
                changesRegionId, changesCountryId,
                dataRegionId, dataCountryId,
                chartsRegionId, chartsCountryId,
                siteStatus, changeType,
                stallCount, powerKilowatt,
                otherEVs, solarCanopy, battery,
                stallType, plugType,
                parkingId, openToId, search,
                latitude, longitude, zoom,
                markerType, markerSize, clusterSize,
                customMarkers, lastModified, version);
    };

}
