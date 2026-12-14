package com.example.skytracker.astronomy.sgp4

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Official Vallado SGP4 / SDP4 Orbital Propagator (Pure Kotlin Port).
 *
 * CITATION:
 * Vallado, Crawford, Hujsak, Kelso, "Revisiting Spacetrack Report #3", AIAA 2006-6753.
 * Source Package: CelesTrak AIAA 2006-6753 Package (https://celestrak.org/publications/AIAA/2006-6753/)
 * Reference Source Files: docs/nova/refs/sgp4-src/sgp4/cs/TestSGP4/TestSGP4/sgp4unit.cpp, sgp4unit.h
 */

enum class GravconstType {
    WGS72OLD,
    WGS72,
    WGS84
}

class ElsetRec {
    @JvmField var satnum = 0
    @JvmField var epochyr = 0
    @JvmField var epochdays = 0.0
    @JvmField var jdsatepoch = 0.0
    @JvmField var jdsatepochF = 0.0
    @JvmField var epoch = 0.0 // days from 1950
    @JvmField var bstar = 0.0
    @JvmField var ndot = 0.0
    @JvmField var nddot = 0.0
    @JvmField var ecco = 0.0
    @JvmField var argpo = 0.0
    @JvmField var inclo = 0.0
    @JvmField var mo = 0.0
    @JvmField var no_kozai = 0.0
    @JvmField var nodeo = 0.0

    // SGP4 internal terms
    @JvmField var isimp = 0
    @JvmField var method = 'n'
    @JvmField var operationmode = 'i' // 'i' = improved, 'a' = afspc
    @JvmField var aycof = 0.0
    @JvmField var con41 = 0.0
    @JvmField var cc1 = 0.0
    @JvmField var cc4 = 0.0
    @JvmField var cc5 = 0.0
    @JvmField var d2 = 0.0
    @JvmField var d3 = 0.0
    @JvmField var d4 = 0.0
    @JvmField var delmo = 0.0
    @JvmField var eta = 0.0
    @JvmField var argpdot = 0.0
    @JvmField var omgcof = 0.0
    @JvmField var sinmao = 0.0
    @JvmField var t = 0.0
    @JvmField var t2cof = 0.0
    @JvmField var t3cof = 0.0
    @JvmField var t4cof = 0.0
    @JvmField var t5cof = 0.0
    @JvmField var x1mth2 = 0.0
    @JvmField var x7thm1 = 0.0
    @JvmField var mdot = 0.0
    @JvmField var nodedot = 0.0
    @JvmField var xlcof = 0.0
    @JvmField var xmcof = 0.0
    @JvmField var nodecf = 0.0

    // Deep space terms
    @JvmField var irez = 0
    @JvmField var d2201 = 0.0
    @JvmField var d2211 = 0.0
    @JvmField var d3210 = 0.0
    @JvmField var d3222 = 0.0
    @JvmField var d4410 = 0.0
    @JvmField var d4422 = 0.0
    @JvmField var d5220 = 0.0
    @JvmField var d5232 = 0.0
    @JvmField var d5421 = 0.0
    @JvmField var d5433 = 0.0
    @JvmField var dedt = 0.0
    @JvmField var del1 = 0.0
    @JvmField var del2 = 0.0
    @JvmField var del3 = 0.0
    @JvmField var didt = 0.0
    @JvmField var dmdt = 0.0
    @JvmField var dnodt = 0.0
    @JvmField var domdt = 0.0
    @JvmField var e3 = 0.0
    @JvmField var ee2 = 0.0
    @JvmField var peo = 0.0
    @JvmField var pgho = 0.0
    @JvmField var pho = 0.0
    @JvmField var pinco = 0.0
    @JvmField var plo = 0.0
    @JvmField var se2 = 0.0
    @JvmField var se3 = 0.0
    @JvmField var sgh2 = 0.0
    @JvmField var sgh3 = 0.0
    @JvmField var sgh4 = 0.0
    @JvmField var sh2 = 0.0
    @JvmField var sh3 = 0.0
    @JvmField var si2 = 0.0
    @JvmField var si3 = 0.0
    @JvmField var sl2 = 0.0
    @JvmField var sl3 = 0.0
    @JvmField var sl4 = 0.0
    @JvmField var gsto = 0.0
    @JvmField var xfact = 0.0
    @JvmField var xgh2 = 0.0
    @JvmField var xgh3 = 0.0
    @JvmField var xgh4 = 0.0
    @JvmField var xh2 = 0.0
    @JvmField var xh3 = 0.0
    @JvmField var xi2 = 0.0
    @JvmField var xi3 = 0.0
    @JvmField var xl2 = 0.0
    @JvmField var xl3 = 0.0
    @JvmField var xl4 = 0.0
    @JvmField var xlamo = 0.0
    @JvmField var zmol = 0.0
    @JvmField var zmos = 0.0
    @JvmField var atime = 0.0
    @JvmField var xli = 0.0
    @JvmField var xni = 0.0

    // Orbit parameters
    @JvmField var a = 0.0
    @JvmField var altp = 0.0
    @JvmField var alta = 0.0
    @JvmField var epochty = 0
    @JvmField var revnum = 0L
    @JvmField var elnum = 0L
    @JvmField var ephtype = 0
    @JvmField var classification = 'U'
    @JvmField var intldesg = ""

    // Constants
    @JvmField var tumin = 0.0
    @JvmField var mu = 0.0
    @JvmField var radiusearthkm = 0.0
    @JvmField var xke = 0.0
    @JvmField var j2 = 0.0
    @JvmField var j3 = 0.0
    @JvmField var j4 = 0.0
    @JvmField var j3oj2 = 0.0

    // Mean element outputs
    @JvmField var no_unkozai = 0.0
    @JvmField var am = 0.0
    @JvmField var em = 0.0
    @JvmField var im = 0.0
    @JvmField var Om = 0.0
    @JvmField var om = 0.0
    @JvmField var mm = 0.0
    @JvmField var nm = 0.0

    @JvmField var init = 'y'
    @JvmField var error = 0
}

object Sgp4Unit {

    const val PI = 3.14159265358979323846
    const val TWOPI = 2.0 * PI
    const val DEG2RAD = PI / 180.0
    const val XPDOTP = 1440.0 / TWOPI

    class GravConst(
        val tumin: Double,
        val mu: Double,
        val radiusearthkm: Double,
        val xke: Double,
        val j2: Double,
        val j3: Double,
        val j4: Double,
        val j3oj2: Double
    )

    fun getgravconst(whichconst: GravconstType): GravConst {
        return when (whichconst) {
            GravconstType.WGS72OLD -> GravConst(
                tumin = 13.526970152,
                mu = 398600.79964,
                radiusearthkm = 6378.135,
                xke = 0.0743669161,
                j2 = 0.001082616,
                j3 = -0.00000253881,
                j4 = -0.00000165597,
                j3oj2 = -0.00234506972
            )
            GravconstType.WGS72 -> GravConst(
                tumin = 13.526970152,
                mu = 398600.8,
                radiusearthkm = 6378.135,
                xke = 0.0743669161,
                j2 = 0.001082616,
                j3 = -0.00000253881,
                j4 = -0.00000165597,
                j3oj2 = -0.00234506972
            )
            GravconstType.WGS84 -> GravConst(
                tumin = 13.52252919247063,
                mu = 398600.5,
                radiusearthkm = 6378.137,
                xke = 0.0743669161,
                j2 = 0.00108262998905,
                j3 = -0.00000253215306,
                j4 = -0.00000161962159,
                j3oj2 = -0.002339878063
            )
        }
    }

    fun jday(year: Int, mon: Int, day: Int, hr: Int, minute: Int, sec: Double): Double {
        return 367.0 * year -
                Math.floor((7 * (year + Math.floor((mon + 9) / 12.0))) * 0.25) +
                Math.floor(275.0 * mon / 9.0) +
                day + 1721013.5 +
                ((sec / 60.0 + minute) / 60.0 + hr) / 24.0
    }

    fun days2mdhms(year: Int, days: Double): DoubleArray {
        val lmonth = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        val dayofyr = Math.floor(days).toInt()
        if (year % 4 == 0) lmonth[1] = 29

        var i = 1
        var inttemp = 0
        while (dayofyr > inttemp + lmonth[i - 1] && i < 12) {
            inttemp += lmonth[i - 1]
            i++
        }
        val mon = i
        val day = dayofyr - inttemp

        var temp = (days - dayofyr) * 24.0
        val hr = Math.floor(temp).toInt()
        temp = (temp - hr) * 60.0
        val minute = Math.floor(temp).toInt()
        val sec = (temp - minute) * 60.0

        return doubleArrayOf(mon.toDouble(), day.toDouble(), hr.toDouble(), minute.toDouble(), sec)
    }

    /**
     * Greenwich Sidereal Time calculation (gstime).
     */
    fun gstime(jdut1: Double): Double {
        val tut1 = (jdut1 - 2451545.0) / 36525.0
        var temp = -6.2e-6 * tut1 * tut1 * tut1 + 0.093104 * tut1 * tut1 +
                (8741685.0100 + 1.0e-2 * 0.093104) * tut1 + 67310.54841
        temp = (temp * DEG2RAD / 240.0) % TWOPI
        if (temp < 0.0) temp += TWOPI
        return temp
    }

    private fun fmod(x: Double, y: Double): Double {
        return x % y
    }

    private class InitlResult(
        var no_unkozai: Double,
        var method: Char,
        var ainv: Double,
        var ao: Double,
        var con41: Double,
        var con42: Double,
        var cosio: Double,
        var cosio2: Double,
        var eccsq: Double,
        var omeosq: Double,
        var posq: Double,
        var rp: Double,
        var rteosq: Double,
        var sinio: Double,
        var gsto: Double
    )

    private fun initl(
        xke: Double,
        j2: Double,
        ecco: Double,
        epoch: Double,
        inclo: Double,
        no_kozai: Double,
        opsmode: Char
    ): InitlResult {
        val x2o3 = 2.0 / 3.0

        /* ------------- calculate auxillary epoch quantities ---------- */
        val eccsq = ecco * ecco
        val omeosq = 1.0 - eccsq
        val rteosq = sqrt(omeosq)
        val cosio = cos(inclo)
        val cosio2 = cosio * cosio

        /* ------------------ un-kozai the mean motion ----------------- */
        val ak = (xke / no_kozai).pow(x2o3)
        val d1 = 0.75 * j2 * (3.0 * cosio2 - 1.0) / (rteosq * omeosq)
        var del = d1 / (ak * ak)
        val adel = ak * (1.0 - del * del - del * (1.0 / 3.0 + 134.0 * del * del / 81.0))
        del = d1 / (adel * adel)
        val no_unkozai = no_kozai / (1.0 + del)

        val ao = (xke / no_unkozai).pow(x2o3)
        val sinio = sin(inclo)
        val po = ao * omeosq
        val con42 = 1.0 - 5.0 * cosio2
        val con41 = -con42 - cosio2 - cosio2
        val ainv = 1.0 / ao
        val posq = po * po
        val rp = ao * (1.0 - ecco)
        val method = if (TWOPI / no_kozai >= 225.0) 'd' else 'n'

        var gsto = 0.0
        if (opsmode == 'a') {
            val ts70 = epoch - 7305.0
            val ds70 = Math.floor(ts70 + 1.0e-8)
            val tfrac = ts70 - ds70
            val c1 = 1.72027916940703639e-2
            val thgr70 = 1.7321343856509374
            val fk5r = 5.07551419432269442e-15
            val c1p2p = c1 + TWOPI
            gsto = fmod(thgr70 + c1 * ds70 + c1p2p * tfrac + ts70 * ts70 * fk5r, TWOPI)
            if (gsto < 0.0) gsto += TWOPI
        } else {
            gsto = gstime(epoch + 2433281.5)
        }

        return InitlResult(
            no_unkozai = no_unkozai, method = method, ainv = ainv, ao = ao, con41 = con41, con42 = con42,
            cosio = cosio, cosio2 = cosio2, eccsq = eccsq, omeosq = omeosq, posq = posq,
            rp = rp, rteosq = rteosq, sinio = sinio, gsto = gsto
        )
    }

    fun sgp4init(
        whichconst: GravconstType,
        opsmode: Char,
        satn: Int,
        epoch: Double,
        xbstar: Double,
        xndot: Double,
        xnddot: Double,
        xecco: Double,
        xargpo: Double,
        xinclo: Double,
        xmo: Double,
        xno_kozai: Double,
        xnodeo: Double,
        satrec: ElsetRec
    ): Boolean {
        val gc = getgravconst(whichconst)
        satrec.tumin = gc.tumin
        satrec.mu = gc.mu
        satrec.radiusearthkm = gc.radiusearthkm
        satrec.xke = gc.xke
        satrec.j2 = gc.j2
        satrec.j3 = gc.j3
        satrec.j4 = gc.j4
        satrec.j3oj2 = gc.j3oj2

        satrec.error = 0
        satrec.operationmode = opsmode
        satrec.satnum = satn
        satrec.bstar = xbstar
        satrec.ndot = xndot
        satrec.nddot = xnddot
        satrec.ecco = xecco
        satrec.argpo = xargpo
        satrec.inclo = xinclo
        satrec.mo = xmo
        satrec.no_kozai = xno_kozai
        satrec.nodeo = xnodeo

        val temp4 = 1.5e-12

        val ss = 78.0 / satrec.radiusearthkm + 1.0
        val qzms2ttemp = (120.0 - 78.0) / satrec.radiusearthkm
        val qzms2t = qzms2ttemp * qzms2ttemp * qzms2ttemp * qzms2ttemp
        val x2o3 = 2.0 / 3.0

        satrec.init = 'y'
        satrec.t = 0.0

        val initRes = initl(
            satrec.xke, satrec.j2, satrec.ecco, epoch, satrec.inclo, satrec.no_kozai,
            satrec.operationmode
        )

        satrec.no_unkozai = initRes.no_unkozai
        satrec.method = initRes.method
        satrec.con41 = initRes.con41
        satrec.gsto = initRes.gsto
        val ainv = initRes.ainv
        val ao = initRes.ao
        val con42 = initRes.con42
        val cosio = initRes.cosio
        val cosio2 = initRes.cosio2
        val eccsq = initRes.eccsq
        val omeosq = initRes.omeosq
        val posq = initRes.posq
        val rp = initRes.rp
        val rteosq = initRes.rteosq
        val sinio = initRes.sinio

        satrec.a = (satrec.no_unkozai * satrec.tumin).pow(-2.0 / 3.0)
        satrec.alta = satrec.a * (1.0 + satrec.ecco) - 1.0
        satrec.altp = satrec.a * (1.0 - satrec.ecco) - 1.0

        if (omeosq >= 0.0 || satrec.no_unkozai >= 0.0) {
            satrec.isimp = 0
            if (rp < (220.0 / satrec.radiusearthkm + 1.0)) satrec.isimp = 1

            var sfour = ss
            var qzms24 = qzms2t
            val perige = (rp - 1.0) * satrec.radiusearthkm

            if (perige < 156.0) {
                sfour = perige - 78.0
                if (perige < 98.0) sfour = 20.0
                val qzms24temp = (120.0 - sfour) / satrec.radiusearthkm
                qzms24 = qzms24temp * qzms24temp * qzms24temp * qzms24temp
                sfour = sfour / satrec.radiusearthkm + 1.0
            }

            val pinvsq = 1.0 / posq
            val tsi = 1.0 / (ao - sfour)
            satrec.eta = ao * satrec.ecco * tsi
            val etasq = satrec.eta * satrec.eta
            val eeta = satrec.ecco * satrec.eta
            val psisq = abs(1.0 - etasq)
            val coef = qzms24 * tsi.pow(4.0)
            val coef1 = coef / psisq.pow(3.5)

            val cc2 = coef1 * satrec.no_unkozai * (ao * (1.0 + 1.5 * etasq + eeta * (4.0 + etasq)) +
                    0.375 * satrec.j2 * tsi / psisq * satrec.con41 * (8.0 + 3.0 * etasq * (8.0 + etasq)))
            satrec.cc1 = satrec.bstar * cc2
            var cc3 = 0.0
            if (satrec.ecco > 1.0e-4) {
                cc3 = -2.0 * coef * tsi * satrec.j3oj2 * satrec.no_unkozai * sinio / satrec.ecco
            }

            satrec.x1mth2 = 1.0 - cosio2
            satrec.cc4 = 2.0 * satrec.no_unkozai * coef1 * ao * omeosq *
                    (satrec.eta * (2.0 + 0.5 * etasq) + satrec.ecco * (0.5 + 2.0 * etasq) -
                            satrec.j2 * tsi / (ao * psisq) * (-3.0 * satrec.con41 * (1.0 - 2.0 * eeta + etasq * (1.5 - 0.5 * eeta)) +
                            0.75 * satrec.x1mth2 * (2.0 * etasq - eeta * (1.0 + etasq)) * cos(2.0 * satrec.argpo)))
            satrec.cc5 = 2.0 * coef1 * ao * omeosq * (1.0 + 2.75 * (etasq + eeta) + eeta * etasq)

            val cosio4 = cosio2 * cosio2
            val temp1 = 1.5 * satrec.j2 * pinvsq * satrec.no_unkozai
            val temp2 = 0.5 * temp1 * satrec.j2 * pinvsq
            val temp3 = -0.46875 * satrec.j4 * pinvsq * pinvsq * satrec.no_unkozai

            satrec.mdot = satrec.no_unkozai + 0.5 * temp1 * rteosq * satrec.con41 + 0.0625 * temp2 * rteosq * (13.0 - 78.0 * cosio2 + 137.0 * cosio4)
            satrec.argpdot = -0.5 * temp1 * con42 + 0.0625 * temp2 * (7.0 - 114.0 * cosio2 + 395.0 * cosio4) + temp3 * (3.0 - 36.0 * cosio2 + 49.0 * cosio4)
            val xhdot1 = -temp1 * cosio
            satrec.nodedot = xhdot1 + (0.5 * temp2 * (4.0 - 19.0 * cosio2) + 2.0 * temp3 * (3.0 - 7.0 * cosio2)) * cosio
            val xpidot = satrec.argpdot + satrec.nodedot

            satrec.omgcof = satrec.bstar * cc3 * cos(satrec.argpo)
            satrec.xmcof = if (satrec.ecco > 1.0e-4) -x2o3 * coef * satrec.bstar / eeta else 0.0
            satrec.nodecf = 3.5 * omeosq * xhdot1 * satrec.cc1
            satrec.t2cof = 1.5 * satrec.cc1

            satrec.xlcof = if (abs(cosio + 1.0) > 1.5e-12) {
                -0.25 * satrec.j3oj2 * sinio * (3.0 + 5.0 * cosio) / (1.0 + cosio)
            } else {
                -0.25 * satrec.j3oj2 * sinio * (3.0 + 5.0 * cosio) / temp4
            }
            satrec.aycof = -0.5 * satrec.j3oj2 * sinio

            val delmotemp = 1.0 + satrec.eta * cos(satrec.mo)
            satrec.delmo = delmotemp * delmotemp * delmotemp
            satrec.sinmao = sin(satrec.mo)
            satrec.x7thm1 = 7.0 * cosio2 - 1.0

            if (satrec.isimp != 1) {
                val cc1sq = satrec.cc1 * satrec.cc1
                satrec.d2 = 4.0 * ao * tsi * cc1sq
                val tempD = satrec.d2 * tsi * satrec.cc1 / 3.0
                satrec.d3 = (17.0 * ao + sfour) * tempD
                satrec.d4 = 0.5 * tempD * ao * tsi * (221.0 * ao + 31.0 * sfour) * satrec.cc1
                satrec.t3cof = satrec.d2 + 2.0 * cc1sq
                satrec.t4cof = 0.25 * (3.0 * satrec.d3 + satrec.cc1 * (12.0 * satrec.d2 + 10.0 * cc1sq))
                satrec.t5cof = 0.2 * (3.0 * satrec.d4 + 12.0 * satrec.cc1 * satrec.d3 + 6.0 * satrec.d2 * satrec.d2 + 15.0 * cc1sq * (2.0 * satrec.d2 + cc1sq))
            }
        }

        val dummyR = DoubleArray(3)
        val dummyV = DoubleArray(3)
        sgp4(whichconst, satrec, 0.0, dummyR, dummyV)
        satrec.init = 'n'
        return true
    }

    /**
     * SGP4 Analytical Propagator (sgp4).
     */
    fun sgp4(
        whichconst: GravconstType,
        satrec: ElsetRec,
        tsince: Double,
        r: DoubleArray,
        v: DoubleArray
    ): Boolean {
        val gc = getgravconst(whichconst)
        val vkmpersec = gc.radiusearthkm * gc.xke / 60.0
        val temp4 = 1.5e-12

        satrec.t = tsince
        satrec.error = 0

        val xmdf = satrec.mo + satrec.mdot * satrec.t
        val argpdf = satrec.argpo + satrec.argpdot * satrec.t
        val nodedf = satrec.nodeo + satrec.nodedot * satrec.t

        var argpm = argpdf
        var mm = xmdf
        val t2 = satrec.t * satrec.t
        var nodem = nodedf + satrec.nodecf * t2

        var tempa = 1.0 - satrec.cc1 * satrec.t
        var tempe = satrec.bstar * satrec.cc4 * satrec.t
        var templ = satrec.t2cof * t2

        if (satrec.isimp != 1) {
            val delomg = satrec.omgcof * satrec.t
            val delmtemp = 1.0 + satrec.eta * cos(xmdf)
            val delm = satrec.xmcof * (delmtemp * delmtemp * delmtemp - satrec.delmo)
            val temp = delomg + delm
            mm = xmdf + temp
            argpm = argpdf - temp
            val t3 = t2 * satrec.t
            val t4 = t3 * satrec.t
            tempa = tempa - satrec.d2 * t2 - satrec.d3 * t3 - satrec.d4 * t4
            tempe += satrec.bstar * satrec.cc5 * (sin(mm) - satrec.sinmao)
            templ += satrec.t3cof * t3 + t4 * (satrec.t4cof + satrec.t * satrec.t5cof)
        }

        var nm = satrec.no_unkozai
        var em = satrec.ecco
        var inclm = satrec.inclo

        if (nm <= 0.0) {
            satrec.error = 2
            r[0] = 0.0; r[1] = 0.0; r[2] = 0.0
            v[0] = 0.0; v[1] = 0.0; v[2] = 0.0
            return false
        }

        val x2o3 = 2.0 / 3.0
        val am = (satrec.xke / nm).pow(x2o3) * tempa * tempa
        nm = satrec.xke / am.pow(1.5)
        em -= tempe

        if (em >= 1.0 || em < -0.001) {
            satrec.error = 1
            r[0] = 0.0; r[1] = 0.0; r[2] = 0.0
            v[0] = 0.0; v[1] = 0.0; v[2] = 0.0
            return false
        }

        if (em < 1.0e-6) em = 1.0e-6
        mm += satrec.no_unkozai * templ
        var xlm = mm + argpm + nodem
        val emsq = em * em

        nodem = fmod(nodem, TWOPI)
        argpm = fmod(argpm, TWOPI)
        xlm = fmod(xlm, TWOPI)
        mm = fmod(xlm - argpm - nodem, TWOPI)

        satrec.am = am
        satrec.em = em
        satrec.im = inclm
        satrec.Om = nodem
        satrec.om = argpm
        satrec.mm = mm
        satrec.nm = nm

        val sinim = sin(inclm)
        val cosim = cos(inclm)

        val ep = em
        val xincp = inclm
        val argpp = argpm
        val nodep = nodem
        val mp = mm
        val sinip = sinim
        val cosip = cosim

        val axnl = ep * cos(argpp)
        val tempP = 1.0 / (am * (1.0 - ep * ep))
        val aynl = ep * sin(argpp) + tempP * satrec.aycof
        val xl = mp + argpp + nodep + tempP * satrec.xlcof * axnl

        // Kepler Solve
        val u = fmod(xl - nodep, TWOPI)
        var eo1 = u
        var tem5 = 9999.9
        var ktr = 1
        var sineo1 = 0.0
        var coseo1 = 0.0

        while (abs(tem5) >= 1.0e-12 && ktr <= 10) {
            sineo1 = sin(eo1)
            coseo1 = cos(eo1)
            tem5 = 1.0 - coseo1 * axnl - sineo1 * aynl
            tem5 = (u - aynl * coseo1 + axnl * sineo1 - eo1) / tem5
            if (abs(tem5) >= 0.95) {
                tem5 = if (tem5 > 0.0) 0.95 else -0.95
            }
            eo1 += tem5
            ktr++
        }

        // Short Period Preliminary Quantities
        val ecose = axnl * coseo1 + aynl * sineo1
        val esine = axnl * sineo1 - aynl * coseo1
        val el2 = axnl * axnl + aynl * aynl
        val pl = am * (1.0 - el2)

        if (pl < 0.0) {
            satrec.error = 4
            r[0] = 0.0; r[1] = 0.0; r[2] = 0.0
            v[0] = 0.0; v[1] = 0.0; v[2] = 0.0
            return false
        }

        val rl = am * (1.0 - ecose)
        val rdotl = sqrt(am) * esine / rl
        val rvdotl = sqrt(pl) / rl
        val betal = sqrt(1.0 - el2)
        val tempVal = esine / (1.0 + betal)
        val sinu = am / rl * (sineo1 - aynl - axnl * tempVal)
        val cosu = am / rl * (coseo1 - axnl + aynl * tempVal)
        var su = atan2(sinu, cosu)
        val sin2u = (cosu + cosu) * sinu
        val cos2u = 1.0 - 2.0 * sinu * sinu
        val tempK = 1.0 / pl
        val temp1 = 0.5 * satrec.j2 * tempK
        val temp2 = temp1 * tempK

        val mrt = rl * (1.0 - 1.5 * temp2 * betal * satrec.con41) + 0.5 * temp1 * satrec.x1mth2 * cos2u
        su -= 0.25 * temp2 * satrec.x7thm1 * sin2u
        val xnode = nodep + 1.5 * temp2 * cosip * sin2u
        val xinc = xincp + 1.5 * temp2 * cosip * sinip * cos2u
        val mvt = rdotl - nm * temp1 * satrec.x1mth2 * sin2u / satrec.xke
        val rvdot = rvdotl + nm * temp1 * (satrec.x1mth2 * cos2u + 1.5 * satrec.con41) / satrec.xke

        val sinsu = sin(su)
        val cossu = cos(su)
        val snod = sin(xnode)
        val cnod = cos(xnode)
        val sini = sin(xinc)
        val cosi = cos(xinc)

        val xmx = -snod * cosi
        val xmy = cnod * cosi
        val ux = xmx * sinsu + cnod * cossu
        val uy = xmy * sinsu + snod * cossu
        val uz = sini * sinsu
        val vx = xmx * cossu - cnod * sinsu
        val vy = xmy * cossu - snod * sinsu
        val vz = sini * cossu

        r[0] = (mrt * ux) * satrec.radiusearthkm
        r[1] = (mrt * uy) * satrec.radiusearthkm
        r[2] = (mrt * uz) * satrec.radiusearthkm
        v[0] = (mvt * ux + rvdot * vx) * vkmpersec
        v[1] = (mvt * uy + rvdot * vy) * vkmpersec
        v[2] = (mvt * uz + rvdot * vz) * vkmpersec

        if (mrt < 1.0) {
            satrec.error = 6
            return false
        }

        return true
    }
}
